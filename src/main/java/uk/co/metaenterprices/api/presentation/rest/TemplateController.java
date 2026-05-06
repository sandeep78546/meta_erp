package uk.co.metaenterprices.api.presentation.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.TemplateService;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.dto.TemplateDto;
import uk.co.metaenterprices.api.domain.dto.jsonview.View;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/templates")
public class TemplateController {

    private final TemplateService templateService;

    private static final Logger log = LoggerFactory.getLogger(TemplateController.class);

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping(produces="application/json")
    public ResponseEntity list() {
        try {
            List<Template> templates = templateService.findAll();
            String result = new ObjectMapper()
                    .writerWithView(View.Basic.class)
                    .writeValueAsString(templates);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @GetMapping(value = "/{templateId}",  produces="application/json")
    public ResponseEntity findById(@PathVariable("templateId") Long templateId) {
        try {
            Template template = templateService.findById(templateId);
            String result = new ObjectMapper()
                    .writerWithView(View.Basic.class)
                    .writeValueAsString(template);

            return ResponseEntity.ok(result);
        } catch (NoSuchElementException nsee) {
            return ResponseEntity.status(404).body(nsee.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @GetMapping("/type/{type}/language/{lang}")
    public ResponseEntity findByTypeAndLanguageId(@PathVariable("type") String type, @PathVariable("lang") Long languageId) {
        try {
            Template template = templateService.findByTypeAndLanguageId(type, languageId);
            return ResponseEntity.ok(template);
        } catch (NoSuchElementException nsee) {
            return ResponseEntity.status(404).body(nsee.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @GetMapping("/{id}/complete")
    public ResponseEntity findByIdComplete(@PathVariable("id") Long templateId) {
        try {
            Template template = templateService.findById(templateId);
            String result = new ObjectMapper().writerWithView(View.Complete.class)
                    .writeValueAsString(template);
            return ResponseEntity.ok(result);
        } catch (NoSuchElementException nsee) {
            return ResponseEntity.status(404).body(nsee.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }

    @GetMapping("/{type}/language/{lang}/complete")
    public ResponseEntity findByTypeAndLanguageIdComplete(@PathVariable("type") String type, @PathVariable("lang") Long languageId) {
        try {
            Template template = templateService.findByTypeAndLanguageId(type, languageId);
            String result = new ObjectMapper().writerWithView(View.Complete.class)
                    .writeValueAsString(template);
            return ResponseEntity.ok(result);
        } catch (NoSuchElementException nsee) {
            return ResponseEntity.status(404).body(nsee.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try
    }


    @PostMapping
    public ResponseEntity create(@RequestBody TemplateDto templateDto) {
        try {
            Template template = new Template(templateDto);
            templateService.save(template);
            return ResponseEntity.ok().body(new TemplateDto(template));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try

    }

    @PutMapping("/{id}")
    public ResponseEntity update(@RequestBody TemplateDto templateDto) {
        try {
            templateService.update(templateDto);
            return ResponseEntity.ok().body(templateDto);
        } catch (NoSuchElementException nsee) {
            return ResponseEntity.status(404).body(nsee.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try

    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable("id") Long id) {
        try {
            templateService.delete(id);
            return ResponseEntity.ok().body("ok");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(e.getMessage());
        }//try

    }


}
