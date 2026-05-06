package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.ArchiveService;
import uk.co.metaenterprices.api.application.GeneratedFileService;
import uk.co.metaenterprices.api.domain.GeneratedFile;
import uk.co.metaenterprices.api.domain.dto.*;
import uk.co.metaenterprices.api.domain.repository.GeneratedFileRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@RequestMapping("/generatedfiles")
@RestController
public class GeneratedFileController {

    private final GeneratedFileRepository generatedFileRepository;

    private final GeneratedFileService generatedFileService;

    private final ArchiveService archiveService;

    public GeneratedFileController(GeneratedFileRepository generatedFileRepository, GeneratedFileService generatedFileService, ArchiveService archiveService) {
        this.generatedFileRepository = generatedFileRepository;
        this.generatedFileService = generatedFileService;
        this.archiveService = archiveService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody GeneratedFileCreateDto generatedFileCreateDto, UriComponentsBuilder uriBuilder) {
        var generatedFile = new GeneratedFile(generatedFileCreateDto);
        generatedFileRepository.save(generatedFile);
        var uri = uriBuilder.path("/genfiles/{id}").buildAndExpand(generatedFile.getId()).toUri();
        return ResponseEntity.created(uri).body(new GeneratedFileDetailDto(generatedFile));
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid GeneratedFileUpdateDto generatedFileUpdateDto, HttpServletRequest request) {
        var generatedFile = generatedFileRepository.getReferenceById(id);



        generatedFileService.updateGeneratedFile(generatedFileUpdateDto, request);
        return ResponseEntity.ok(new GeneratedFileFullDetailDto(generatedFile));
    }

    @GetMapping
    public ResponseEntity<Page<GeneratedFileListDto>> list(Pageable pageable) {
        var page = generatedFileRepository.findAll(pageable).map(GeneratedFileListDto::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping(value = "/download/{id}", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> download(@PathVariable("id") Long id) throws IOException {
        var generatedFile = generatedFileRepository.getReferenceById(id);

        generatedFile.setContent(archiveService.populateBase64inHtml(generatedFile.getContent()));

        generatedFileService.writeFile(generatedFile);

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=" + generatedFile.getName() + ".pdf");
        headers.setContentDispositionFormData(generatedFile.getName() + ".pdf", generatedFile.getName() + ".pdf");

        String PATH = System.getProperty("user.dir") + "/documents/";

        String directoryName = "";

        if (generatedFile.getContract() != null) {
            directoryName = PATH.concat(generatedFile.getContract().getOrderCode());
        } else if (generatedFile.getOffer()!= null) {
            directoryName = PATH.concat(generatedFile.getOffer().getOrderCode());
        }

        String fileName = generatedFile.getName() + ".pdf";
        Path path = Path.of(directoryName + "/" + fileName);
        byte[] contents = Files.readAllBytes(path);

        //Files.deleteIfExists(path);

        return ResponseEntity
                .ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType("application/pdf"))
                .body(contents);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var generatedFile = generatedFileRepository.getReferenceById(id);
        generatedFile.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/hard/{id}")
    @Transactional
    public ResponseEntity hardDelete(@PathVariable("id") Long id) {
        try {
            generatedFileRepository.deleteById(id);
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error hard deleting document: " + e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var generatedFile = generatedFileRepository.getReferenceById(id);
        return ResponseEntity.ok(new GeneratedFileDetailDto(generatedFile));
    }

    @GetMapping("/withcontent/{id}")
    public ResponseEntity fullDetail(@PathVariable("id") Long id) {
        var generatedFile = generatedFileRepository.getReferenceById(id);
        return ResponseEntity.ok(new GeneratedFileFullDetailDto(generatedFile));
    }
}
