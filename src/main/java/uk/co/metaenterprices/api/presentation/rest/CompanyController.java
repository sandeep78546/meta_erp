package uk.co.metaenterprices.api.presentation.rest;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.CompanyService;
import uk.co.metaenterprices.api.application.FilesStorageServiceImpl;
import uk.co.metaenterprices.api.domain.Company;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.dto.CompanyCreateDto;
import uk.co.metaenterprices.api.domain.dto.CompanyDetailDto;
import uk.co.metaenterprices.api.domain.dto.CompanyListDto;
import uk.co.metaenterprices.api.domain.dto.CompanyUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.FileTypeEnum;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;

import java.io.IOException;

@RestController
@RequestMapping("/companies")
@SecurityRequirement(name = "bearer-key")
public class CompanyController {

    private final CompanyRepository companyRepository;

    private final FilesStorageServiceImpl storageService;

    private final CompanyService companyService;

    static final Logger log = LoggerFactory.getLogger("CompanyController");

    public CompanyController(CompanyRepository companyRepository, FilesStorageServiceImpl storageService, CompanyService companyService) {
        this.companyRepository = companyRepository;
        this.storageService = storageService;
        this.companyService = companyService;
    }

    @PostMapping
    public ResponseEntity<CompanyDetailDto> create(@RequestBody @Valid CompanyCreateDto companyCreateDto, UriComponentsBuilder uriBuilder, HttpServletRequest request) {
        Company company = companyService.create(companyCreateDto, request);
        var uri = uriBuilder.path("/companies/{id}").buildAndExpand(company.getId()).toUri();
        return ResponseEntity.created(uri).body(new CompanyDetailDto(company));
    }

    @GetMapping
    public ResponseEntity<Page<CompanyListDto>> list(Pageable pageable) {
        var page = companyRepository.findAllByActiveTrue(pageable).map(CompanyListDto::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CompanyDetailDto> update(@PathVariable("id") Long id, @RequestBody @Valid CompanyUpdateDto companyUpdateDto, HttpServletRequest request) throws IOException {
        var company = companyRepository.getReferenceById(id);
        companyService.update(company, companyUpdateDto, request);
        return ResponseEntity.ok(new CompanyDetailDto(company));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable("id") Long id, HttpServletRequest request) {
        companyService.delete(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var company = companyRepository.getReferenceById(id);
        return ResponseEntity.ok(new CompanyDetailDto(company));
    }

    @GetMapping(value = "/files/{filename:.+}", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE})
    @ResponseBody
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Resource file = storageService.load(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "filename=\"" + file.getFilename() + "\"").body(file);
    }


    @PostMapping("/upload/logo/{companyId}")
    public ResponseEntity<FileResponseMessage> uploadCompanyLogoFile(@RequestParam("file") MultipartFile file, @PathVariable("companyId") Long companyId) {
        return companyService.uploadFile(file, companyId, FileTypeEnum.LOGO);
    }

    @PostMapping("/upload/footer/{companyId}")
    public ResponseEntity<FileResponseMessage> uploadCompanyFooterFile(@RequestParam("file") MultipartFile file, @PathVariable("companyId") Long companyId) {
        return companyService.uploadFile(file, companyId, FileTypeEnum.FOOTER);
    }

    @PostMapping("/upload/stamp/{companyId}")
    public ResponseEntity<FileResponseMessage> uploadCompanyStampFile(@RequestParam("file") MultipartFile file, @PathVariable("companyId") Long companyId) {
        return companyService.uploadFile(file, companyId, FileTypeEnum.STAMP);
    }

}
