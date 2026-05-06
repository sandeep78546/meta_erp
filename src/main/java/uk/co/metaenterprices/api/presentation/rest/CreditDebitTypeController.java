package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.CreditDebitTypeService;
import uk.co.metaenterprices.api.domain.CreditDebitType;
import uk.co.metaenterprices.api.domain.dto.CreditDebitTypeDto;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/creditDebitTypes")
public class CreditDebitTypeController {

    static final Logger log = LoggerFactory.getLogger(CreditDebitTypeController.class);

    private final CreditDebitTypeService creditDebitTypeService;

    public CreditDebitTypeController(CreditDebitTypeService creditDebitTypeService) {
        this.creditDebitTypeService = creditDebitTypeService;
    }

    @GetMapping
    public ResponseEntity listAll() {
        try {
            List<CreditDebitType> types = creditDebitTypeService.findAll();
            return ResponseEntity.ok(types);
        } catch (Exception e) {
            String message = String.format("Error listing creditDebitTypes: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(creditDebitTypeService.getById(id));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error looking for creditDebitType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error looking for creditDebitType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @PostMapping
    public ResponseEntity createCreditDebitType(@RequestBody CreditDebitType creditDebitType) {
        try {
            CreditDebitType newType = creditDebitTypeService.create(creditDebitType);
            return ResponseEntity.ok(newType);
        } catch (Exception e) {
            String message = String.format("Error creating creditDebitType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity updatePackType(@PathVariable("id") Long id, @RequestBody CreditDebitTypeDto type, HttpServletRequest request) {
        try {
            CreditDebitType updatedType = creditDebitTypeService.update(id, type, request);
            return ResponseEntity.ok(updatedType);
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error updating creditDebitType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error updating creditDebitType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePackType(@PathVariable("id") Long id) {
        try {
            creditDebitTypeService.delete(id);
            return ResponseEntity.ok("CreditDebitType with ID " + id + " was deleted.");
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error deleting creditDebitType: %s", nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error deleting creditDebitType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

}
