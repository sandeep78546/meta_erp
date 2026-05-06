package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.metaenterprices.api.application.ProcessDocumentService;
import uk.co.metaenterprices.api.domain.dto.DocumentRegenerateDto;
import uk.co.metaenterprices.api.domain.dto.GeneratePackingListDocumentsDto;
import uk.co.metaenterprices.api.infra.exception.RequiredKeyNotProvidedException;
import uk.co.metaenterprices.api.infra.exception.ValidationException;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/documents")
public class DocumentController {

    private final ProcessDocumentService processDocumentService;

    private static final Logger log = LoggerFactory.getLogger(DocumentController.class);

    public DocumentController(ProcessDocumentService processDocumentService) {
        this.processDocumentService = processDocumentService;
    }

    @PostMapping("/regenerate")
    public ResponseEntity create(@RequestBody DocumentRegenerateDto documentRegenerateDto, HttpServletRequest request) {
        try {
            processDocumentService.regenerate(documentRegenerateDto.generatedFileId(), documentRegenerateDto.contractId(),request);
            return ResponseEntity.status(HttpStatus.OK).body("OK");

        } catch (ValidationException ve) {
            log.error("Error type {} with message {}", ve.getClass(),ve.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).body(ve.getMessage());

        } catch (RequiredKeyNotProvidedException e) {
            log.error("Error type {} with message {}", e.getClass(),e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(),e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @PostMapping("/packing-list-related-documents")
    public ResponseEntity generatePackingListRelatedDocuments(@RequestBody GeneratePackingListDocumentsDto generatePackingListDocumentsDto, HttpServletRequest request) {
        try {
            processDocumentService.generatePackingListRelatedDocuments(generatePackingListDocumentsDto.contractId(), generatePackingListDocumentsDto.packingListId(), request);
            return ResponseEntity.status(HttpStatus.OK).body("OK");

        } catch (NoSuchElementException e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }
}
