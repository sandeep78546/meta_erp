package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;
import uk.co.metaenterprices.api.application.PaymentTypeService;
import uk.co.metaenterprices.api.domain.PaymentType;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeCreateDto;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeDetailDto;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeUpdateDto;

import java.net.URI;
import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/paymentTypes")
public class PaymentTypeController {

    static final Logger log = LoggerFactory.getLogger(PaymentTypeController.class);

    private final PaymentTypeService paymentTypeService;

    public PaymentTypeController(PaymentTypeService paymentTypeService) {
        this.paymentTypeService = paymentTypeService;
    }

    @GetMapping
    public ResponseEntity listAll() {
        try {
            List<PaymentType> paymentTypes = paymentTypeService.findAll();
            return ResponseEntity.ok(paymentTypes);
        } catch (Exception e) {
            String message = String.format("Error listing paymentTypes: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(paymentTypeService.getById(id));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error looking for paymentType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error looking for paymentType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }


    @PostMapping
    public ResponseEntity<?> createPaymentType(@RequestBody PaymentTypeCreateDto paymentTypeCreateDto) {
        try {
            PaymentType newPaymentType = paymentTypeService.createPaymentType(paymentTypeCreateDto);
            URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                    .buildAndExpand(newPaymentType.getId()).toUri();
            return ResponseEntity.created(location).body(new PaymentTypeDetailDto(newPaymentType));
        } catch (Exception e) {
            String message = String.format("Error creating new paymentType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePaymentType(@PathVariable Long id, @RequestBody PaymentTypeUpdateDto paymentTypeUpdateDto, HttpServletRequest request) {
        try {
            PaymentType updatedPaymentType = paymentTypeService.updatePaymentType(id, paymentTypeUpdateDto, request);
            return ResponseEntity.ok(new PaymentTypeDetailDto(updatedPaymentType));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error updating paymentType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error updating paymentType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> softDeletePaymentType(@PathVariable Long id) {
        try {
            paymentTypeService.deletePaymentType(id);
            return ResponseEntity.noContent().build();
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error soft deleting paymentType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error soft deleting paymentType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

}
