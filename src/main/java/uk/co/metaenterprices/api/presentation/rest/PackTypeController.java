package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.PackTypeService;
import uk.co.metaenterprices.api.domain.PackType;
import uk.co.metaenterprices.api.domain.dto.PackTypeDto;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/packTypes")
public class PackTypeController {

    static final Logger log = LoggerFactory.getLogger(PackTypeController.class);

    private final PackTypeService packTypeService;

    public PackTypeController(PackTypeService packTypeService) {
        this.packTypeService = packTypeService;
    }

    @GetMapping
    public ResponseEntity listAll() {
        try {
            List<PackType> currencies = packTypeService.findAll();
            return ResponseEntity.ok(currencies);
        } catch (Exception e) {
            String message = String.format("Error listing packTypes: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @GetMapping("/{id}")
    public ResponseEntity findById(@PathVariable("id") Long id) {
        try {
            return ResponseEntity.ok(packTypeService.getById(id));
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error looking for packType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error looking for packType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }//try
    }

    @PostMapping
    public ResponseEntity createPackType(@RequestBody PackType packType) {
        try {
            PackType newPackType = packTypeService.create(packType);
            return ResponseEntity.ok(newPackType);
        } catch (Exception e) {
            String message = String.format("Error creating packType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity updatePackType(@PathVariable("id") Long id, @RequestBody PackTypeDto packType, HttpServletRequest request) {
        try {
            PackType updatedPackType = packTypeService.update(id, packType, request);
            return ResponseEntity.ok(updatedPackType);
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error updating packType with id %s: %s", id, nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error updating packType with id %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity deletePackType(@PathVariable("id") Long id) {
        try {
            packTypeService.delete(id);
            return ResponseEntity.ok("PackType with ID " + id + " was deleted.");
        } catch (NoSuchElementException nsee) {
            String message = String.format("Error deleting packType: %s", nsee.getMessage());
            log.error(message);
            return ResponseEntity.status(404).body(message);
        } catch (Exception e) {
            String message = String.format("Error deleting packType: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

}
