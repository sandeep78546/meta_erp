package uk.co.metaenterprices.api.application;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.UploadedFile;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.UploadedFileRepository;
import uk.co.metaenterprices.api.infra.exception.FileNameValidationException;
import uk.co.metaenterprices.api.presentation.rest.ContractController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class UploadedFileService {

    private final ContractRepository  contractRepository;
    private final EntityManager em;
    private final EntityManagerFactory emf;
    private final FileNameValidationService fileNameValidationService;
    private final UploadedFileRepository  uploadedFileRepository;

    private static final Logger log = LoggerFactory.getLogger(UploadedFileService.class);

    public UploadedFileService(ContractRepository contractRepository, EntityManager em, EntityManagerFactory emf, FileNameValidationService fileNameValidationService, UploadedFileRepository uploadedFileRepository) {
        this.contractRepository = contractRepository;
        this.em = em;
        this.emf = emf;
        this.fileNameValidationService = fileNameValidationService;
        this.uploadedFileRepository = uploadedFileRepository;
    }

    public FileResponseMessage uploadFileToContract(MultipartFile file, Long contractId) {
        try {
            Contract contract = contractRepository.findById(contractId).orElseThrow(
                    () -> new NoSuchElementException("No Contract found with ID " + contractId));
            String directoryName = createDirectory(contract.getOrderCode());
            String fileName =
                    constructFileName(file.getOriginalFilename(), contract.getOrderCode());
            UploadedFile uploadedFile = new UploadedFile();
            uploadedFile.setContract(contract);
            uploadedFile.setFileName(fileName);
            uploadedFile
                    .setUrl(MvcUriComponentsBuilder
                            .fromMethodName(ContractController.class, "downloadFileFromDisk",
                                    contract.getId(), uploadedFile.getId(), null)
                            .build().toUriString());
            contract.getUploadedFiles().add(uploadedFile);
            em.merge(contract);
            saveFile(directoryName, fileName, file);
            return new FileResponseMessage("Uploaded the file successfully: " + fileName);
        } catch (NoSuchElementException e) {
            return new FileResponseMessage("Contract not found with ID: " + contractId);
        } catch (IOException e) {
            return new FileResponseMessage("Could not save the file: " + file.getOriginalFilename()
                    + ". Error: " + e.getMessage());
        } catch (Exception e) {
            return new FileResponseMessage("Unexpected error occurred while uploading the file: "
                    + file.getOriginalFilename() + ". Error: " + e.getMessage());
        }
    }

    private String constructFileName(String originalFileName, String orderCode) {

        String extension = "";
        int extensionIndex = originalFileName.lastIndexOf('.');
        if (extensionIndex > 0) {
            extension = originalFileName.substring(extensionIndex); // Includes the dot
        }

        String safeFileName =
                originalFileName.substring(0, extensionIndex).replaceAll("[^a-zA-Z0-9\\-_]", "_");

        return safeFileName + "_" + orderCode + extension;
    }

    private void saveFile(String directoryName, String fileName, MultipartFile multipartFile)
            throws IOException {
        Path filePath = Paths.get(directoryName, fileName);
        Files.write(filePath, multipartFile.getBytes());
    }

    public String createDirectory(String orderCode) {
        // NEW: CRITICAL VALIDATION - PREVENTS DIRECTORY NAMING PROBLEMS
        String normalizedOrderCode = (orderCode == null) ? "" : orderCode.trim();
        log.info("Validating directory name integrity: original='{}', normalized='{}'", orderCode, normalizedOrderCode);

        // Create a temporary contract for validation (since we only have the orderCode)
        Contract tempContract = new Contract();
        tempContract.setOrderCode(normalizedOrderCode);

        FileNameValidationService.ValidationResult validation =
                fileNameValidationService.validateDirectoryName(normalizedOrderCode, tempContract);

        if (validation.isBlocking()) {
            String errorMsg = "Invalid directory name blocked: " + validation.getSummary();
            log.error(errorMsg);
            throw new FileNameValidationException(errorMsg);
        }

        if (!validation.isValid()) {
            log.warn("Problems detected in directory name: {}", validation.getSummary());
            // Can continue with warnings, but logs the problem
        }

        log.info("Directory name validation completed successfully");

        // CORRECTION: Now create directory with validated name
        String PATH = System.getProperty("user.dir") + "/documents/";
        Path directoryPath = Paths.get(PATH, normalizedOrderCode);
        try {
            Files.createDirectories(directoryPath);
            log.info("Directory created successfully: {}", directoryPath);
        } catch (IOException e) {
            log.error("Failed to create directory: {}", directoryPath, e);
            throw new RuntimeException("Failed to create directory: " + directoryPath, e);
        }
        return directoryPath.toString();
    }

    public FileResponseMessage deleteFileFromContract(Long fileId, Long contractId) {
        try {
            Contract contract = contractRepository.findById(contractId)
                    .orElseThrow(() -> new NoSuchElementException(
                            "Contract with ID " + contractId + " not found"));
            UploadedFile fileToDelete = contract.getUploadedFiles().stream()
                    .filter(file -> file.getId().equals(fileId)).findFirst().orElseThrow(
                            () -> new NoSuchElementException("File not found with ID: " + fileId));
            contract.getUploadedFiles().remove(fileToDelete);
            uploadedFileRepository.delete(fileToDelete);
            em.merge(contract);
            Path path = Paths.get(System.getProperty("user.dir"), "documents",
                    contract.getOrderCode(), fileToDelete.getFileName());
            Files.deleteIfExists(path);
            return new FileResponseMessage(
                    "File deleted successfully: " + fileToDelete.getFileName());
        } catch (NoSuchElementException e) {
            return new FileResponseMessage(e.getMessage());
        } catch (IOException e) {
            return new FileResponseMessage(
                    "Error deleting the file from storage: " + e.getMessage());
        } catch (Exception e) {
            return new FileResponseMessage("Could not delete the file. Error: " + e.getMessage());
        }
    }

    public List<UploadedFile> getFilesForContract(Long contractId) {
        return contractRepository.findById(contractId).map(Contract::getUploadedFiles).orElseThrow(
                () -> new NoSuchElementException("Contract not found with ID " + contractId));
    }

    public UploadedFile getFileForContract(Long contractId, Long fileId) {
        return contractRepository.findById(contractId)
                .flatMap(contract -> contract.getUploadedFiles().stream()
                        .filter(file -> file.getId().equals(fileId)).findFirst())
                .orElseThrow(() -> new NoSuchElementException("File not found with ID: " + fileId));
    }


}
