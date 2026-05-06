package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.*;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.GeneratedFile;
import uk.co.metaenterprices.api.domain.UploadedFile;
import uk.co.metaenterprices.api.domain.dto.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.ProductRepository;
import uk.co.metaenterprices.api.domain.repository.StageRepository;
import uk.co.metaenterprices.api.infra.exception.RequiredKeyNotProvidedException;
import uk.co.metaenterprices.api.infra.exception.ValidationException;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/contracts")
public class ContractController {

    private final ContractRepository contractRepository;

    private final ContractService contractService;

    private final ActionService actionService;

    private final ContractAssociationService contractAssociationService;

    private final UploadedFileService uploadedFileService;

    private static final Logger log = LoggerFactory.getLogger(ContractController.class);
    private final ArchiveService archiveService;


    public ContractController(ContractRepository contractRepository, ContractService contractService, StageRepository stageRepository, ActionService actionService, ProductRepository productRepository, LogService logService, UserService userService, EntityManager em, ContractAssociationService contractAssociationService, UploadedFileService uploadedFileService, ArchiveService archiveService) {
        this.contractRepository = contractRepository;
        this.contractService = contractService;
        this.actionService = actionService;
        this.contractAssociationService = contractAssociationService;
        this.uploadedFileService = uploadedFileService;
        this.archiveService = archiveService;
    }

    @PostMapping
    public ResponseEntity create(@RequestBody @Valid ContractCreateDto contractCreateDto, UriComponentsBuilder uriBuilder, HttpServletRequest request) {
        try {

            Contract contract = contractService.create(contractCreateDto, request);

            actionService.perform(contract, request);

            var uri = uriBuilder.path("/contracts/{id}").buildAndExpand(contract.getId()).toUri();
            return ResponseEntity.created(uri).build();
//            return ResponseEntity.created(uri).body(new ContractDetailDto(contract));

        } catch (IllegalArgumentException ve) {
            log.error("Error type {} with message {}", ve.getClass(), ve.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ve.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @PostMapping("{contractId}/move/{stageId}")
    public ResponseEntity move(@PathVariable("contractId") Long contractId, @PathVariable("stageId") Long stageId, HttpServletRequest request) {
        try {

            actionService.move(contractId, stageId, request);
            return ResponseEntity.ok("OK");

        } catch (ValidationException ve) {

            log.error("Error type {} with message {}", ve.getClass(), ve.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ve.getMessage());

        } catch (RequiredKeyNotProvidedException e) {

            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {

            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }

    @GetMapping
    public ResponseEntity<Page<ContractListDto>> list(Pageable pageable) {
        var page = contractRepository.findAllByActiveTrue(pageable).map(ContractListDto::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/contractsForAssociation/{productId}")
    public ResponseEntity listContractsForAssociation(@PathVariable("productId") Long productId) {
        try {
            return ResponseEntity.ok(contractAssociationService.listContractsForAssociation(productId));

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }


    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody ContractUpdateDto contractUpdateDto, HttpServletRequest request) {
        try {
            Contract contract = contractRepository.findById(id)
                    .orElseThrow(() -> new NoSuchElementException(String.format("Contract with ID %s was NOT found", id)));

            if (contractAssociationService.validateContractAssociations(contract, contractUpdateDto.sale())) {
                contract = contractService.update(id, contractUpdateDto, request);
                // return ResponseEntity.ok(new ContractDetailDto(contract));
                return ResponseEntity.ok(new ContractResumedDto(contract));
            } else {
                throw new IllegalArgumentException("Contract does not have enough balance for association");
            }//if
        } catch (IllegalArgumentException e) {
            log.error("Error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());

        } catch (NoSuchElementException e) {
            log.error("Error: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error: {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var contract = contractRepository.getReferenceById(id);
        contract.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        try {
            var contract = contractRepository.getReferenceById(id);
            // change archiveId for base64
            for (GeneratedFile generatedFile:contract.getGeneratedFiles()){
                generatedFile.setContent(archiveService.populateBase64inHtml(generatedFile.getContent()));
            }
            return ResponseEntity.ok(new ContractDetailDto(contract));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @GetMapping("test/{id}")
    public ResponseEntity test(@PathVariable("id") Long id) {
        try {
            Contract contract = contractRepository.getReferenceById(id);

//            ModelMapper mapper = new ModelMapper();
//            ContractTestDto dto = mapper.map(contract, ContractTestDto.class);
            return ResponseEntity.accepted().body(new ContractDetailDto(contract));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PutMapping("cancel/{id}")
    public ResponseEntity cancel(@PathVariable("id") Long id, @RequestBody ContractUpdateDto contractUpdateDto, HttpServletRequest request) {
        try {
            Contract contract = contractRepository.getReferenceById(id);
            contract.updateInfo(contractUpdateDto);
            return ResponseEntity.ok(new ContractDetailDto(contractService.updateStatus(id, ContractStatusEnum.CANCELLED, request)));
        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @PutMapping("close/{id}")
    public ResponseEntity close(@PathVariable("id") Long id, HttpServletRequest request) {
        try {
            Contract contract = contractService.updateStatus(id, ContractStatusEnum.CLOSED, request);
            return ResponseEntity.ok(new ContractDetailDto(contract));
        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PostMapping("{dealProductId}/associateWith/{purchaseContractId}")
    public ResponseEntity associateContract(@PathVariable("dealProductId") Long dealProductId, @PathVariable("purchaseContractId") Long purchaseContractId) {
        try {
            contractAssociationService.associateContractToDealProduct(dealProductId, purchaseContractId);
            return ResponseEntity.ok("OK");

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (IllegalAccessException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }


    @GetMapping("{saleContractId}/associatedContracts")
    public ResponseEntity listAssociatedContractsIds(@PathVariable("saleContractId") Long saleContractId) {
        try {
            return ResponseEntity.ok(contractAssociationService.listAssociatedContractsIds(saleContractId));

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (IllegalAccessException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }


    @GetMapping("{purchaseContractId}/listProductsRemainingBalance")
    public ResponseEntity listProductsRemainingBalance(@PathVariable("purchaseContractId") Long purchaseContractId) {
        try {
            return ResponseEntity.ok(contractService.listProductsRemainingBalance(purchaseContractId));

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (IllegalAccessException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }



    @GetMapping("{saleContractId}/associatedContractsWithOrderCode")
    public ResponseEntity listAssociatedContractsOrderCode(@PathVariable("saleContractId") Long saleContractId) {
        try {
            return ResponseEntity.ok(contractAssociationService.listAssociatedContractsOrderCode(saleContractId));

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (IllegalAccessException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }


    @GetMapping("/sale-contracts-with-pending-products/{contractId}/{productId}")
    public ResponseEntity<List<String>> listPendingContracts(
            @PathVariable Long contractId,
            @PathVariable Long productId) {

        List<String> pendingOrderCodes = contractService.checkPendingContracts(contractId, productId);
        return ResponseEntity.ok().body(pendingOrderCodes);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity listByStatus(@PathVariable("status") String status) {
        try {
            return ResponseEntity.ok(contractService.listByStatus(status));

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PostMapping("/listByCriteria")
    public ResponseEntity listByCriteria(@RequestBody ContractListCriteriaDto contractListCriteriaDto) {
        try {
            return ResponseEntity.ok(contractService.listByCriteria(contractListCriteriaDto));
        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try

    }


    @Transactional
    @PostMapping("/upload/{contractId}/files")
    public ResponseEntity<FileResponseMessage> uploadContractFiles(@RequestParam("file") MultipartFile file, @PathVariable("contractId") Long contractId) {
        return ResponseEntity.status(HttpStatus.OK).body(uploadedFileService.uploadFileToContract(file, contractId));
    }

    @DeleteMapping("/delete/{contractId}/files/{fileId}")
    @Transactional
    public ResponseEntity<FileResponseMessage> deleteFileFromContract(@PathVariable Long contractId, @PathVariable Long fileId) {
        FileResponseMessage response = uploadedFileService.deleteFileFromContract(fileId, contractId);
        if (response.getMessage().startsWith("File deleted successfully")) {
            return ResponseEntity.ok(response);
        } else if (response.getMessage().startsWith("Contract not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else if (response.getMessage().startsWith("File not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{contractId}/files")
    public ResponseEntity<List<UploadedFile>> listFilesForContract(@PathVariable Long contractId) {
        try {
            List<UploadedFile> files = uploadedFileService.getFilesForContract(contractId);
            if (files.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            return ResponseEntity.ok(files);
        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(null);
        }
    }

    @GetMapping("/download/{contractId}/files/{fileId}")
    public ResponseEntity<Resource> downloadFileFromDisk(@PathVariable Long contractId, @PathVariable Long fileId, HttpServletRequest request) {
        try {
            UploadedFile uploadedFile = uploadedFileService.getFileForContract(contractId, fileId);
            if (uploadedFile == null) {
                log.error("File with ID {} not found for contract {}", fileId, contractId);
                return ResponseEntity.notFound().build();
            }

            String directoryName = uploadedFileService.createDirectory(uploadedFile.getContract().getOrderCode());
            String fileName = uploadedFile.getFileName();
            Path filePath = Paths.get(directoryName).resolve(fileName);
            if (!Files.exists(filePath)) {
                log.error("File with name {} not found on disk", fileName);
                return ResponseEntity.notFound().build();
            }

            Resource fileResource = new UrlResource(filePath.toUri());
            if (!fileResource.exists() || !fileResource.isReadable()) {
                log.error("File with name {} not readable", fileName);
                return ResponseEntity.notFound().build();
            }

            String mimeType = URLConnection.guessContentTypeFromName(fileName);
            if (mimeType == null) {
                mimeType = "application/octet-stream"; // Fallback MIME type
            }

            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mimeType))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileResource.getFilename() + "\"")
                    .body(fileResource);
        } catch (Exception e) {
            log.error("Error downloading file with ID {} for contract {}: {}", fileId, contractId, e.getMessage());
            return ResponseEntity.internalServerError().body(null);
        }
    }

}
