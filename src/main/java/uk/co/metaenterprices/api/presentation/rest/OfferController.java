package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import uk.co.metaenterprices.api.application.OfferService;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.Offer;
import uk.co.metaenterprices.api.domain.UploadedFile;
import uk.co.metaenterprices.api.domain.dto.ContractDetailDto;
import uk.co.metaenterprices.api.domain.dto.ContractSearchDto;
import uk.co.metaenterprices.api.domain.dto.OfferDto;
import uk.co.metaenterprices.api.domain.dto.OfferListDto;
import uk.co.metaenterprices.api.domain.enumarated.OfferTypeEnum;
import uk.co.metaenterprices.api.domain.repository.OfferRepository;

import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/offers")
public class OfferController {

    private final OfferService offerService;

    private static final Logger log = LoggerFactory.getLogger(ContractController.class);

    public OfferController(OfferService offerService, OfferRepository offerRepository) {
        this.offerService = offerService;
    }

    @GetMapping
    public ResponseEntity findAll() {
        try {
            List<OfferListDto> offers = offerService.findAll().stream().map(OfferListDto::new).collect(Collectors.toList());
            return ResponseEntity.status(HttpStatus.OK).body(offers);

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            Offer offer = offerService.findById(id);
            return ResponseEntity.status(HttpStatus.OK).body(new OfferDto(offer));

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @PostMapping
    public ResponseEntity create(@RequestBody OfferDto offerDto, HttpServletRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(offerService.create(offerDto, request));
        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }
    }

    @PutMapping
    public ResponseEntity update(@RequestBody OfferDto offerDto, HttpServletRequest request) {
        try {
            return ResponseEntity.status(HttpStatus.OK).body(offerService.update(offerDto, request));

        } catch (NoSuchElementException e) {
            log.error("Error: {}" , e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable("id") Long id) {
        try {
            offerService.delete(id);
            return ResponseEntity.noContent().build();

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PostMapping("/promote/{id}")
    public ResponseEntity promote(@PathVariable("id") Long id, HttpServletRequest request) {
        try {
            Contract contract = offerService.promoteToContract(id, request);
            return ResponseEntity.status(HttpStatus.OK).body(new ContractDetailDto(contract));

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (IllegalArgumentException iae) {
            log.error("Error {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(iae.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PostMapping("/cancel/{id}")
    public ResponseEntity cancel(@PathVariable("id") Long id) {
        try {
            offerService.cancel(id);
            return ResponseEntity.status(HttpStatus.OK).body("OK");

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (IllegalArgumentException iae) {
            log.error("Error {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(iae.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @GetMapping("/associationCandidates/{id}")
    public ResponseEntity listContractAssociationCandidates(@PathVariable("id") Long id, HttpServletRequest request) {
        try {
            List<Contract> contracts = offerService.findOfferAssociationCandidates(id, request);
            return ResponseEntity.status(HttpStatus.OK).body(contracts.stream()
                    .map(c -> new ContractSearchDto(c)).collect(Collectors.toList()));

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (IllegalArgumentException iae) {
            log.error("Error {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(iae.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @PutMapping("/associate/{offerId}/withContract/{contractId}")
    public ResponseEntity listContractAssociationCandidates(@PathVariable("offerId") Long offerId, @PathVariable("contractId") Long contractId, HttpServletRequest request) {
        try {
            offerService.associateOfferWithContract(offerId,contractId, request);
            return ResponseEntity.status(HttpStatus.OK).body("OK");

        } catch (NoSuchElementException nse) {
            log.error("Error {}", nse.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(nse.getMessage());

        } catch (IllegalArgumentException iae) {
            log.error("Error {}", iae.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(iae.getMessage());

        } catch (Exception e) {
            log.error("Error {}", e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }



    @Transactional
    @PostMapping("/upload/{offerId}/files")
    public ResponseEntity<FileResponseMessage> uploadOfferFiles(@RequestParam("file") MultipartFile file, @PathVariable("offerId") Long offerId) {
        return ResponseEntity.status(HttpStatus.OK).body(offerService.uploadFileToOffer(file, offerId));
    }

    @DeleteMapping("/delete/{offerId}/files/{fileId}")
    @Transactional
    public ResponseEntity<FileResponseMessage> deleteFileFromOffer(@PathVariable Long offerId, @PathVariable Long fileId) {
        FileResponseMessage response = offerService.deleteFileFromOffer(fileId, offerId);
        if (response.getMessage().startsWith("File deleted successfully")) {
            return ResponseEntity.ok(response);
        } else if (response.getMessage().startsWith("Offer not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else if (response.getMessage().startsWith("File not found")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        } else {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/{offerId}/files")
    public ResponseEntity<List<UploadedFile>> listFilesForOffer(@PathVariable Long offerId) {
        try {
            List<UploadedFile> files = offerService.getFilesForOffer(offerId);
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

    @GetMapping("/download/{offerId}/files/{fileId}")
    public ResponseEntity<Resource> downloadFileFromDisk(@PathVariable Long offerId, @PathVariable Long fileId, HttpServletRequest request) {
        try {
            UploadedFile uploadedFile = offerService.getFileForOffer(offerId, fileId);
            if (uploadedFile == null) {
                log.error("File with ID {} not found for offer {}", fileId, offerId);
                return ResponseEntity.notFound().build();
            }

            String directoryName = offerService.createDirectory(uploadedFile.getOffer().getOrderCode());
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
            log.error("Error downloading file with ID {} for offer {}: {}", fileId, offerId, e.getMessage());
            return ResponseEntity.internalServerError().body(null);
        }
    }




}
