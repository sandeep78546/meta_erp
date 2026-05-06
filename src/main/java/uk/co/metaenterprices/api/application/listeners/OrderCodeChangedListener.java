package uk.co.metaenterprices.api.application.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.FileNameValidationService;
import uk.co.metaenterprices.api.application.FilesStorageServiceImpl;
import uk.co.metaenterprices.api.application.UploadedFileService;
import uk.co.metaenterprices.api.application.events.OrderCodeChangedEvent;
import uk.co.metaenterprices.api.domain.UploadedFile;
import uk.co.metaenterprices.api.domain.repository.UploadedFileRepository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Component
public class OrderCodeChangedListener {

    private static final Logger log = LoggerFactory.getLogger(OrderCodeChangedListener.class);

    private final UploadedFileRepository uploadedFileRepository;
    private final FilesStorageServiceImpl storageService;
    private final FileNameValidationService fileNameValidationService;
    private final ContractService contractService;
    private final UploadedFileService uploadedFileService;

    public OrderCodeChangedListener(
            UploadedFileRepository uploadedFileRepository,
            FilesStorageServiceImpl storageService,
            FileNameValidationService fileNameValidationService,
            ContractService contractService,
            UploadedFileService uploadedFileService) {
        this.uploadedFileRepository = uploadedFileRepository;
        this.storageService = storageService;
        this.fileNameValidationService = fileNameValidationService;
        this.contractService = contractService;
        this.uploadedFileService = uploadedFileService;
    }

    @Async
    @TransactionalEventListener
    public void onOrderCodeChanged(OrderCodeChangedEvent event) {
        String oldCode = event.getOldOrderCode();
        String newCode = event.getNewOrderCode();
        Long contractId = event.getContractId();

        try {
            log.info("Starting migration for contract {}: {} -> {}", contractId, oldCode, newCode);

            String root = System.getProperty("user.dir") + "/documents";
            Path oldDir = Paths.get(root, oldCode);
            Path newDir = Paths.get(root, newCode);

            // Validate new directory name via existing service
            uploadedFileService.createDirectory(newCode); // ensures validation and creation

            if (Files.exists(oldDir)) {
                // Move entire directory content to newDir
                Files.walk(oldDir).forEach(path -> {
                    try {
                        Path relative = oldDir.relativize(path);
                        Path target = newDir.resolve(relative);
                        if (Files.isDirectory(path)) {
                            Files.createDirectories(target);
                        } else {
                            Files.createDirectories(target.getParent());
                            Files.move(path, target);
                        }
                    } catch (Exception e) {
                        throw new RuntimeException("Error migrating file: " + path, e);
                    }
                });
                // Delete old directory if empty
                Files.deleteIfExists(oldDir);
            } else {
                log.warn("Old directory does not exist: {}", oldDir);
            }

            // Update metadata and physical files: filenames embed orderCode; adjust names
            List<UploadedFile> files = uploadedFileRepository.findByContract_Id(contractId);
            for (UploadedFile uf : files) {
                String name = uf.getFileName();
                if (name != null && oldCode != null && newCode != null && name.contains(oldCode)) {
                    String newName = name.replace(oldCode, newCode);
                    // Rename physical file on disk
                    try {
                        Path oldFile = Paths.get(newDir.toString(), name);
                        Path newFile = Paths.get(newDir.toString(), newName);
                        if (Files.exists(oldFile)) {
                            Files.move(oldFile, newFile);
                        } else {
                            log.warn("Expected file to rename not found: {}", oldFile);
                        }
                    } catch (Exception re) {
                        log.error("Error renaming file {} to {}: {}", name, newName, re.getMessage(), re);
                    }
                    uf.setFileName(newName);
                    uploadedFileRepository.save(uf);
                }
            }

            log.info("Migration finished for contract {}", contractId);
        } catch (Exception e) {
            log.error("Migration failed for contract {}: {}", contractId, e.getMessage(), e);
        }
    }
}