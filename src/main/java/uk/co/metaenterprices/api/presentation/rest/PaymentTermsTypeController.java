package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.PaymentTermsTypeService;
import uk.co.metaenterprices.api.domain.PaymentTermsType;
import uk.co.metaenterprices.api.domain.dto.PaymentTermsTypeDto;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/paymentTermsTypes")
public class PaymentTermsTypeController {

    static final Logger log = LoggerFactory.getLogger(PaymentTermsTypeController.class);

    private final PaymentTermsTypeService paymentTermsTypeService;

    public PaymentTermsTypeController(PaymentTermsTypeService paymentTermsTypeService) {
        this.paymentTermsTypeService = paymentTermsTypeService;
    }

    @GetMapping
    public ResponseEntity listAll() {
        try {
            List<PaymentTermsType> paymentTermsTypes = paymentTermsTypeService.findAll();
            return ResponseEntity.ok(paymentTermsTypes);
        } catch (Exception e) {
            String message = String.format("Error listing paymentTermsTypes: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(paymentTermsTypeService.getById(id));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error looking for paymentTermsType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error looking for paymentTermsType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @PostMapping
    public ResponseEntity<?> createPaymentTermsType(@RequestBody PaymentTermsType paymentTermsType) {
        try {
            PaymentTermsType newPaymentTermsType = paymentTermsTypeService.create(paymentTermsType);
            return ResponseEntity.ok(newPaymentTermsType);
        } catch (Exception e) {
            String message = String.format("Error creating paymentTermsType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePaymentTermsType(@PathVariable("id") Long id, @RequestBody PaymentTermsTypeDto paymentTermsTypeDetails, HttpServletRequest request) {
        try {
            PaymentTermsType updatedPaymentTermsType = paymentTermsTypeService.update(id, paymentTermsTypeDetails, request);
            return ResponseEntity.ok(updatedPaymentTermsType);
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error updating paymentTermsType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error updating paymentTermsType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePaymentTermsType(@PathVariable("id") Long id) {
        try {
            paymentTermsTypeService.softDelete(id);
            return ResponseEntity.ok("paymentTermsType with ID " + id + " was soft deleted.");
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error deleting paymentTermsType: %s", nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error deleting paymentTermsType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }


}
