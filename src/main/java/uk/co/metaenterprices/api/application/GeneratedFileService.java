package uk.co.metaenterprices.api.application;

import com.itextpdf.html2pdf.HtmlConverter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.GeneratedFileUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.domain.repository.GeneratedFileRepository;
import uk.co.metaenterprices.api.infra.exception.FileNameValidationException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogRepository;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.NoSuchElementException;
import java.util.Optional;

@Service
public class GeneratedFileService {

    private final LogRepository logRepository;
    private final CompanyRepository companyRepository;
    private GeneratedFileRepository generatedFileRepository;
    private UserService userService;
    private LogService logService;
    private JsonComparatorService jsonComparatorService;
    private ArchiveService archiveService;
    private final FileNameValidationService fileNameValidationService;

    private static final Logger log = LoggerFactory.getLogger(ProcessDocumentService.class);

    public GeneratedFileService(GeneratedFileRepository generatedFileRepository,
            UserService userService, LogService logService,
            JsonComparatorService jsonComparatorService, LogRepository logRepository,
            CompanyRepository companyRepository, ArchiveService archiveService,
            FileNameValidationService fileNameValidationService) {
        this.generatedFileRepository = generatedFileRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.logRepository = logRepository;
        this.companyRepository = companyRepository;
        this.archiveService = archiveService;
        this.fileNameValidationService = fileNameValidationService;
    }


    public void writeFile(GeneratedFile generatedFile) {

        String PATH = System.getProperty("user.dir") + "/documents/";
        String orderCode = "";
        String directoryName = "";

        if (generatedFile.getContract() != null) {
            orderCode = generatedFile.getContract().getOrderCode();
        } else if (generatedFile.getOffer() != null) {
            orderCode = generatedFile.getOffer().getOrderCode();
        }
        String normalizedOrderCode = orderCode == null ? "" : orderCode.trim();
        java.nio.file.Path directoryPathN = java.nio.file.Paths.get(PATH, normalizedOrderCode);
        directoryName = directoryPathN.toString();
        log.info("DEBUG: Directory assembly for GeneratedFileService. orderCode='{}' normalized='{}'", orderCode, normalizedOrderCode);

        // NEW: CRITICAL VALIDATION - PREVENTS DIRECTORY NAMING PROBLEMS IN FILE WRITING
        if (orderCode != null && !orderCode.trim().isEmpty()) {
            log.info("Validating directory name integrity before file writing: {} (normalized: {})", orderCode, normalizedOrderCode);

            // Create a temporary contract for validation
            Contract tempContract = new Contract();
            tempContract.setOrderCode(normalizedOrderCode);

            FileNameValidationService.ValidationResult validation =
                    fileNameValidationService.validateDirectoryName(normalizedOrderCode, tempContract);

            if (validation.isBlocking()) {
                String errorMsg = "Invalid directory name blocked during file writing: "
                        + validation.getSummary();
                log.error(errorMsg);
                throw new FileNameValidationException(errorMsg);
            }

            if (!validation.isValid()) {
                log.warn("Problems detected in directory name during file writing: {}",
                        validation.getSummary());
                // Can continue with warnings, but logs the problem
            }

            log.info("Directory name validation completed successfully before file writing");
        }

        String fileName = generatedFile.getName() + ".pdf";

        File directory = new File(directoryName);
        if (!directory.exists()) {
            // OLD CODE (commented):
            // directory.mkdirs();
            //
            // PROBLEM: mkdirs() doesn't provide detailed error information
            // and doesn't validate the directory name before creation.

            // CORRECTION: Use more robust directory creation with better error handling
            boolean created = directory.mkdirs();
            if (!created && !directory.exists()) {
                log.error("Failed to create directory: {}", directoryName);
                throw new RuntimeException("Failed to create directory: " + directoryName);
            }
            log.info("Directory created successfully: {}", directoryName);
        }

        try {
            byte[] decodedBytes = Base64.getDecoder().decode(generatedFile.getContent());
            String html = new String(decodedBytes);
            HtmlConverter.convertToPdf(html, new FileOutputStream(java.nio.file.Paths.get(directoryName, fileName).toString()));
            log.info("File written successfully: {}/{}", directoryName, fileName);
        } catch (IOException e) {
            log.error("Error writing file: {}/{}", directoryName, fileName, e);
            e.printStackTrace();
            System.exit(-1);
        }
    }

    @Transactional
    public void updateGeneratedFile(GeneratedFileUpdateDto dto, HttpServletRequest request) {
        Optional<GeneratedFile> optionalGeneratedFile = generatedFileRepository.findById(dto.id());
        if (optionalGeneratedFile.isPresent()) {
            GeneratedFile generatedFile = optionalGeneratedFile.get();

            try {
                // Retrieve the user from the request token
                User user = userService.findUserByToken(request);

                JSONObject jsonHistory = new JSONObject();

                Long version = logRepository.countLogsByModuleAndDataId(ModuleEnum.GENERATED_FILE,
                        generatedFile.getId());
                version = version + 1;
                jsonHistory.put("id", generatedFile.getId());
                jsonHistory.put("version", version);
                jsonHistory.put("name", generatedFile.getName());
                jsonHistory.put("content", generatedFile.getContent());
                jsonHistory.put("contractId", generatedFile.getContract().getId());

                // Log the changes
                logService.register(ModuleEnum.GENERATED_FILE, generatedFile.getId(), user.getId(),
                        LogActionEnum.UPDATED, jsonHistory.toString());

            } catch (Exception e) {
                e.printStackTrace();
            }

            // Process content through archive service to remove src from images
            var newDto = new GeneratedFileUpdateDto(dto.id(), archiveService.removeSrcFromImg(dto.content()));

            // Update file information in the object
            generatedFile.updateInfo(newDto);

            // Save changes to database
            generatedFileRepository.save(generatedFile);

            // Update physical file on file system
            writeFile(generatedFile);
        } else {
            throw new RuntimeException("GeneratedFile não encontrado");
        }
    }

    @Transactional
    public GeneratedFile persistGeneratedFile(Long packingListId, Contract contract, Template template,
            Long generatedFileId, String html) throws Exception {
        log.info(" = Persist generated file process STARTED = ");
        log.info("Template name {}", template.getName());
        log.info("Contract code {}", contract.getOrderCode());

        GeneratedFile generatedFile = null;

        // CORRECTION: Check if template already contains orderCode before concatenating
        String documentName;
        if (template.getName().contains(contract.getOrderCode())) {
            // If template already contains orderCode, use only template name
            documentName = template.getName();
            log.info("Template already contains orderCode, avoiding duplication: {}", documentName);
        } else {
            // If it doesn't contain, concatenate normally
            documentName = template.getName().concat("_").concat(contract.getOrderCode().trim());
            log.info("Concatenating template with orderCode: {}", documentName);
        }

        // NEW: CRITICAL VALIDATION - PREVENTS NOMENCLATURE PROBLEMS
        log.info("Validating file name integrity: {}", documentName);
        FileNameValidationService.ValidationResult validation =
                fileNameValidationService.validateFileName(documentName, contract);

        if (validation.isBlocking()) {
            String errorMsg = "Invalid file name blocked: " + validation.getSummary();
            log.error(errorMsg);
            throw new FileNameValidationException(errorMsg);
        }

        if (!validation.isValid()) {
            log.warn("Problems detected in file name: {}", validation.getSummary());
            // Can continue with warnings, but logs the problem
        }

        log.info("File name validation completed successfully");

        generatedFile = searchGeneratedFile(packingListId, contract, generatedFileId, documentName);

        boolean newFile = shouldCreateNewGeneratedFile(generatedFile, template, packingListId, contract);

        GeneratedFile gf = verifyCreationOrUpdate(generatedFile, packingListId, template, html, documentName, contract, newFile);

        log.info("About to persist the generated file");
        generatedFileRepository.save(gf);
        log.info(" = Persist generated file process FINISHED = ");

        updateInvoiceNumber(contract, template, newFile);

        log.info("About to save the generated file");
        writeFile(gf);
        log.info(" = Saving file process FINISHED = ");

        return gf;

    }

    private GeneratedFile searchGeneratedFile(Long packingListId, Contract contract, Long generatedFileId, String documentName) {
        log.info("Looking for the current generated file ID {} in the database", generatedFileId);

        GeneratedFile generatedFile;
        if (generatedFileId != null) {
            generatedFile = generatedFileRepository.findById(generatedFileId)
                    .orElseThrow(() -> new NoSuchElementException(
                            "No document with ID " + generatedFileId + " was found"));
        } else {
            if (documentName.contains("PACKING_LIST") || documentName.contains("COMMERCIAL_INVOICE")) {
                generatedFile =
                        generatedFileRepository.getByTypeAndContractIdAndPackingListId(documentName, contract.getId(), packingListId);
            } else {
                if (documentName.contains(TemplateTypeEnum.CREDIT_NOTE_DETACHED.name()) || documentName.contains(TemplateTypeEnum.DEBIT_NOTE_DETACHED.name())) {
                    generatedFile = null;
                } else {
                    generatedFile =
                            generatedFileRepository.getByTypeAndContractId(documentName, contract.getId());
                }//if
            }//if
        }
        return generatedFile;
    }


    private GeneratedFile verifyCreationOrUpdate(GeneratedFile generatedFile, Long packingListId, Template template,
                                                 String html, String documentName, Contract contract, boolean newFile ) {
        GeneratedFile gf;

        if (newFile) {
            log.info("Generated file NOT FOUND in the database");

            gf = new GeneratedFile();

            log.info("Creating a new file and setting new content");
            gf.setContent(new String(Base64.getEncoder().encode(html.getBytes())));
            gf.setName(documentName);
            gf.setContract(contract);
            gf.setActive(true);
            gf.setTemplateId(template.getId());
            gf.setPackingListId(packingListId);

        } else {
            log.info("Generated file found in the database");
            log.info("Setting new content to generated file");

            gf = generatedFileRepository.getReferenceById(generatedFile.getId());
            gf.setContent(new String(Base64.getEncoder().encode(html.getBytes())));

            if (gf.getPackingListId() == null) {
                gf.setPackingListId(packingListId);
            }

        }//if

        return gf;
    }


    private boolean shouldCreateNewGeneratedFile(GeneratedFile generatedFile, Template template, Long packingListId, Contract contract) {
        if (generatedFile == null) {
            return true;
        }//if

        if (generatedFile.getPackingListId() == null) {
            return false;
        }//if

        return switch (template.getType()) {
            case PACKING_LIST, COMMERCIAL_INVOICE -> !contract.getPackingLists().stream()
                    .anyMatch(pl -> pl.getId().equals(packingListId));
            default -> false;
        };
    }

    private void updateInvoiceNumber(Contract contract, Template template, boolean newFile) {
        log.info("Checking if it is the case to update INVOICE NUMBER");
        if ((newFile) && (template.getType().equals(TemplateTypeEnum.PROFORMA_INVOICE))) {
            log.info("INVOICE NUMBER needs to be updated. Working on it...");
            if (contract.getSale().getMetaCompany() != null) {
                Company company = contract.getSale().getMetaCompany();
                company.setSalesInvoiceNumber(company.getSalesInvoiceNumber() + 1);
                companyRepository.save(company);
                log.info("Generated new INVOICE NUMBER {} to Company {}",
                        company.getSalesInvoiceNumber(), company.getName());
                log.info("INVOICE NUMBER updated successfully");
            } else {
                log.error("Sale company is null");
                throw new RuntimeException("Sale company is null");
            } // if
        } else {
            log.info("There is no need to update INVOICE NUMBER");
        } // if
    }


    @Transactional
    public GeneratedFile persistGeneratedFile(Offer offer, Template template, Long generatedTypeId,
            String html) throws Exception {
        log.info(" = Persist generated file process STARTED for Offer = ");
        log.info("Template name {}", template.getName());
        log.info("Offer code {}", offer.getOrderCode());

        GeneratedFile generatedFile;

        // OLD CODE (commented):
        // String documentName = template.getName().concat("_").concat(offer.getOrderCode());
        //
        // PROBLEM: If template.getName() already contains the orderCode,
        // this would cause duplication in the file name.
        // Example: template="BC_MECOM25-331" + "_" + orderCode="MECOM25-331"
        // Result: "BC_MECOM25-331_MECOM25-331" (duplicated!)

        // CORRECTION: Check if template already contains orderCode before concatenating
        String documentName;
        if (template.getName().contains(offer.getOrderCode())) {
            // If template already contains orderCode, use only template name
            documentName = template.getName();
            log.info("Template already contains orderCode, avoiding duplication: {}", documentName);
        } else {
            // If it doesn't contain, concatenate normally
            documentName = template.getName().concat("_").concat(offer.getOrderCode().trim());
            log.info("Concatenating template with orderCode: {}", documentName);
        }

        // NEW: CRITICAL VALIDATION - PREVENTS NOMENCLATURE PROBLEMS FOR OFFERS
        log.info("Validating file name integrity for Offer: {}", documentName);
        // For offers, we create a temporary contract for validation
        Contract tempContract = new Contract();
        tempContract.setOrderCode(offer.getOrderCode());

        FileNameValidationService.ValidationResult validation =
                fileNameValidationService.validateFileName(documentName, tempContract);

        if (validation.isBlocking()) {
            String errorMsg = "Invalid file name blocked for Offer: " + validation.getSummary();
            log.error(errorMsg);
            throw new FileNameValidationException(errorMsg);
        }

        if (!validation.isValid()) {
            log.warn("Problems detected in file name for Offer: {}", validation.getSummary());
            // Can continue with warnings, but logs the problem
        }

        log.info("File name validation completed successfully for Offer");

        log.info("Looking for the current generated file in the database");

        // OLD CODE (commented - with duplication):
        // generatedFile = generatedFileRepository.getByTypeAndOfferId(
        // template.getName().concat("_").concat(offer.getOrderCode()), offer.getId());
        //
        // PROBLEM: The system was building the file name TWICE:
        // 1. First created the documentName variable (line above)
        // 2. Then built the same name again in the search
        //
        // This caused:
        // - Unnecessary string concatenation operations
        // - Less efficient code
        // - Possibility of errors if the construction logic changed

        // ✅ CORRECTION: Using the documentName variable already created, avoiding duplication
        // Now the name is built only once and reused
        generatedFile = generatedFileRepository.getByTypeAndOfferId(documentName, offer.getId());

        GeneratedFile gf;

        if (generatedFile == null) {
            log.info("Generated file NOT FOUND in the database for Offer");

            gf = new GeneratedFile();

            log.info("Creating a new file and setting new content for Offer");
            gf.setContent(new String(Base64.getEncoder().encode(html.getBytes())));
            gf.setName(documentName);
            // Assuming GeneratedFile has a method to set Offer similar to setContract
            gf.setOffer(offer);
            gf.setActive(true);
            gf.setTemplateId(template.getId());
            gf.setGeneratedTypeId(generatedTypeId);

        } else {
            log.info("Generated file found in the database for Offer");
            log.info("Setting new content to generated file for Offer");

            gf = generatedFileRepository.getReferenceById(generatedFile.getId());
            gf.setContent(new String(Base64.getEncoder().encode(html.getBytes())));
        }

        log.info("About to persist the generated file for Offer");
        generatedFileRepository.save(gf);
        log.info(" = Persist generated file process FINISHED for Offer = ");

        log.info("About to save the generated file for Offer");
        writeFile(gf);
        log.info(" = Saving file process FINISHED for Offer = ");

        return gf;
    }

    public void delete(Long id) throws Exception {
        log.info("About to delete generated file with ID {}", id);
        generatedFileRepository.deleteById(id);
        log.info("Generated file with ID {} was deleted", id);
    }

}
