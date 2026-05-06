package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import uk.co.metaenterprices.api.domain.Archive;
import uk.co.metaenterprices.api.domain.Company;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.CompanyCreateDto;
import uk.co.metaenterprices.api.domain.dto.CompanyUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.FileTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ArchiveRepository;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.io.IOException;
import java.util.Base64;
import java.util.NoSuchElementException;
import java.util.Objects;

@Service
public class CompanyService {

    static final Logger log = LoggerFactory.getLogger("CompanyService");

    private final CompanyRepository companyRepository;

    private final LogService logService;

    private final JsonComparatorService jsonComparatorService;

    private final UserService userService;

    private final EntityManager em;

    public CompanyService(CompanyRepository companyRepository, LogService logService, JsonComparatorService jsonComparatorService, UserService userService, EntityManager em) {
        this.companyRepository = companyRepository;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.userService = userService;
        this.em = em;
    }

    @Transactional
    public ResponseEntity<FileResponseMessage> uploadFile(MultipartFile file, Long companyId, FileTypeEnum fileType) {
        try {
            validateFile(file);
            var company = companyRepository.findById(companyId).orElseThrow(() -> new NoSuchElementException("Company not found with ID: " + companyId));
            String base64Encoded = Base64.getEncoder().encodeToString(file.getBytes());
            updateCompanyFile(company, base64Encoded, fileType);
            String message = "Uploaded the " + fileType.name().toLowerCase() + " file successfully: " + file.getOriginalFilename();
            return ResponseEntity.status(HttpStatus.OK).body(new FileResponseMessage(message));
        } catch (NoSuchElementException | IOException e) {
            String message = "Could not upload the " + fileType.name().toLowerCase() + " file: " + file.getOriginalFilename() + ". Error: " + e.getMessage();
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new FileResponseMessage(message));
        }
    }

    public void validateFile(MultipartFile file) throws IOException {
        if (!Objects.equals(file.getContentType(), "image/jpeg") && !Objects.equals(file.getContentType(), "image/png")) {
            throw new IOException("Only JPEG and PNG files are allowed");
        }
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IOException("File size must be less than 5 MB");
        }
    }

    @Transactional
    public Company create(CompanyCreateDto companyCreateDto, HttpServletRequest request) {
        try {
            // Create a new Company entity from the DTO
            Company company = new Company(companyCreateDto);

            // Retrieve the user from the request token
            User user = userService.findUserByToken(request);

            // Persist the new company entity
            em.persist(company);

            // Log the creation action
            logService.register(ModuleEnum.COMPANY, company.getId(), user.getId(), LogActionEnum.CREATED);

            return company;
        } catch (NoSuchElementException e) {
            log.error("Error creating company: User not found", e);
            throw new RuntimeException("User not found", e);
        } catch (Exception e) {
            log.error("Error creating company", e);
            throw new RuntimeException("An error occurred while creating the company", e);
        }
    }

    @Transactional
    public Company update(Company company, CompanyUpdateDto companyUpdateDto, HttpServletRequest request) throws IOException {
        try {
            // Retrieve the user from the request token
            User user = userService.findUserByToken(request);

            // Convert the old and new company data to JSON for comparison
            ObjectMapper mapper = new ObjectMapper();
            CompanyUpdateDto oldCompanyUpdateDto = new CompanyUpdateDto(company);
            String oldJson = mapper.writeValueAsString(oldCompanyUpdateDto);
            String newJson = mapper.writeValueAsString(companyUpdateDto);

            // Log the changes
            logService.register(ModuleEnum.COMPANY, company.getId(), user.getId(), LogActionEnum.UPDATED,
                    jsonComparatorService.compare(oldJson, newJson, ModuleEnum.COMPANY.toString()).toString());

            // Update the company information
            company.updateInfo(companyUpdateDto);

            // Merge the updated company entity
            em.merge(company);

            return company;
        } catch (NoSuchElementException e) {
            log.error("Error updating company: Company not found", e);
            throw new IOException("Company not found", e);
        } catch (Exception e) {
            log.error("Error updating company", e);
            throw new IOException("An error occurred while updating the company", e);
        }
    }

    @Transactional
    public Company delete(Long id, HttpServletRequest request) {
        try {
            // Retrieve the company entity
            Company company = companyRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Company not found with ID: " + id));

            User user = userService.findUserByToken(request);

            // Log the changes
            logService.register(ModuleEnum.COMPANY, company.getId(), user.getId(), LogActionEnum.DELETED);

            // Set the company as inactive
            company.setActive(false);

            // Merge the updated company entity
            em.merge(company);

            return company;
        } catch (NoSuchElementException e) {
            log.error("Error deleting company: Company not found", e);
            throw new RuntimeException("Company not found", e);
        } catch (Exception e) {
            log.error("Error deleting company", e);
            throw new RuntimeException("An error occurred while deleting the company", e);
        }
    }

    @Transactional
    public void updateCompanyFile(Company company, String base64Encoded, FileTypeEnum fileType) {
        var archive = new Archive();
        archive.setContent(base64Encoded);

        archive = em.merge(archive);

        switch (fileType) {
            case LOGO:
                company.setLogoFile(base64Encoded);
                company.setArchiveLogoId(archive.getId());
                break;
            case FOOTER:
                company.setFooterFile(base64Encoded);
                company.setArchiveFooterId(archive.getId());
                break;
            case STAMP:
                company.setStampFile(base64Encoded);
                company.setArchiveStampId(archive.getId());
                break;
        }
        companyRepository.save(company);
    }
}
