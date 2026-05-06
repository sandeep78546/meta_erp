package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.DetachedNoteService;
import uk.co.metaenterprices.api.domain.DetachedNote;

import java.util.List;

@RestController
@RequestMapping("/detachedNote")
public class DetachedNoteController {

    static final Logger log = LoggerFactory.getLogger(DetachedNoteController.class);

    private final DetachedNoteService detachedNoteService;

    public DetachedNoteController(DetachedNoteService detachedNoteService) {
        this.detachedNoteService = detachedNoteService;
    }


    @GetMapping("/contract/{id}")
    public ResponseEntity listByContract(@PathVariable Long id) {
        try {
            List<DetachedNote> notes = detachedNoteService.listByContract(id);
            return ResponseEntity.ok(notes);
        } catch (Exception e) {
            String message = String.format("Error listing detached notes for contract ID %s : %s ", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @GetMapping("{id}")
    public ResponseEntity getDetachedNote(@PathVariable Long id) {
        try {
            DetachedNote detachedNote = detachedNoteService.getById(id);
            return ResponseEntity.ok(detachedNote);
        } catch (Exception e) {
            String message = String.format("Error getting detached note for ID %s : %s ", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }


    @PostMapping
    public ResponseEntity save(@RequestBody DetachedNote detachedNote, HttpServletRequest request) {
        try {
            detachedNoteService.save(detachedNote, request);
            return ResponseEntity.ok(detachedNote);
        } catch (Exception e) {
            String message = String.format("Error creating detached note: %s", e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }


    @PutMapping("/document/{id}")
    public ResponseEntity generateDocument(@PathVariable Long id, HttpServletRequest request) {
        try {
            detachedNoteService.generateDocument(id, request);
            return ResponseEntity.ok("OK");
        } catch (Exception e) {
            String message = String.format("Error creating document for detached note %s: %s", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("document/{id}")
    public ResponseEntity deleteDocument(@PathVariable Long id) {
        try {
            detachedNoteService.removeDocument(id);
            return ResponseEntity.ok("Generated file with ID " + id + " was deleted");
        } catch (Exception e) {
            String message = String.format("Error deleting generated file with ID %s : %s ", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

    @DeleteMapping("{id}")
    public ResponseEntity delete(@PathVariable Long id) {
        try {
            detachedNoteService.delete(id);
            return ResponseEntity.ok("Detached note with ID " + id + " was deleted");
        } catch (Exception e) {
            String message = String.format("Error deleting detached note with ID %s : %s ", id, e.getMessage());
            log.error(message);
            return ResponseEntity.internalServerError().body(message);
        }
    }

}
