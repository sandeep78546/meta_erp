package uk.co.metaenterprices.api.presentation.rest;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.metaenterprices.api.application.ContractReactivationService;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/contracts/reactivate")
@SecurityRequirement(name = "bearer-key")
public class ContractReactivationController {

    private static final Logger log = LoggerFactory.getLogger(ContractReactivationController.class);

    private final ContractReactivationService contractReactivationService;

    public ContractReactivationController(ContractReactivationService contractReactivationService) {
        this.contractReactivationService = contractReactivationService;
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity reactivate(@PathVariable("id") Long id)  {
        try {
            contractReactivationService.reactivate(id);
            return ResponseEntity.ok("OK");

        } catch (NoSuchElementException e) {
            log.error("Error: {}", e.getMessage());
            return ResponseEntity.status(404).body(e.getMessage());

        } catch (IllegalArgumentException e) {
            log.error("Error: {}", e.getMessage());
            return ResponseEntity.status(409).body(e.getMessage());

        } catch (Exception e) {
            log.error("Error type {} with message {}", e.getClass(), e.getMessage());
            return ResponseEntity.internalServerError().body(e.getMessage());

        }//try
    }

}
