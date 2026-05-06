package uk.co.metaenterprices.api.presentation.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.FilesStorageServiceImpl;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.domain.Archive;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.UserCreateDto;
import uk.co.metaenterprices.api.domain.dto.UserDetailDto;
import uk.co.metaenterprices.api.domain.dto.UserListDto;
import uk.co.metaenterprices.api.domain.dto.UserUpdateDto;
import uk.co.metaenterprices.api.domain.repository.AccessGroupRepository;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.domain.repository.UserRepository;
import uk.co.metaenterprices.api.infra.exception.UserRegistrationException;

import java.io.IOException;
import java.util.Base64;
import java.util.NoSuchElementException;
import java.util.Objects;

@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {

    private UserRepository userRepository;

    private CompanyRepository companyRepository;

    private AccessGroupRepository accessGroupRepository;

    private UserService userService;

    private FilesStorageServiceImpl fileStorageService;

    private EntityManager em;

    @Autowired
    public UserController(UserRepository userRepository, CompanyRepository companyRepository, AccessGroupRepository accessGroupRepository, UserService userService, EntityManager em) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.accessGroupRepository = accessGroupRepository;
        this.userService = userService;
        this.fileStorageService = new FilesStorageServiceImpl();
        this.em = em;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid UserCreateDto userCreateDto, UriComponentsBuilder uriBuilder) {

        var user = new User(userCreateDto);
        user.getPermissions().forEach(permission -> {
            var company = companyRepository.getReferenceById(permission.getCompany().getId());
            permission.setCompany(company);
            var accessgroup = accessGroupRepository.getReferenceById(permission.getAccessGroup().getId());
            permission.setAccessGroup(accessgroup);
            permission.setUser(user);
        });
        String password = userCreateDto.password();
        String passwordMatch = userCreateDto.passwordConfirmation();
        if (userRepository.existsUsersByUsername(userCreateDto.username())) {
            throw new UserRegistrationException("User " + userCreateDto.username() + " alredy exists");
        }
        user.setPassword(userService.setPassword(password, passwordMatch));
        em.persist(user);
        var uri = uriBuilder.path("/users/{id}").buildAndExpand(user.getId()).toUri();
        return ResponseEntity.ok(uri);
    }

    @GetMapping
    public ResponseEntity<Page<UserListDto>> list(@PageableDefault(size = 1000, sort = "name") Pageable pageable) {
        var page = userRepository.findAll(pageable).map(UserListDto::new);
        return ResponseEntity.ok(page);
    }


    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid UserUpdateDto userUpdateDto, HttpServletRequest request) throws JsonProcessingException {
        var user = userRepository.getReferenceById(id);
        userService.update(user, userUpdateDto, request);
        return ResponseEntity.ok(new UserDetailDto(user));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var user = userRepository.getReferenceById(id);
        user.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var user = userRepository.getReferenceById(id);
        return ResponseEntity.ok(new UserDetailDto(user));
    }


    @PostMapping("/upload/signature/{userId}")
    @Transactional
    public ResponseEntity<FileResponseMessage> uploadUserSignature(@RequestParam("file") MultipartFile file, @PathVariable("userId") Long userId) {
        String message = "";
        try {
            // Validate file type
            if (!Objects.equals(file.getContentType(), "image/jpeg") && !Objects.equals(file.getContentType(), "image/png")) {
                return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new FileResponseMessage("Only JPEG and PNG files are allowed for signatures"));
            }

            // Find the user by ID
            var user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));

            // Convert file to Base64
            byte[] bytes = file.getBytes();
            String base64Encoded = Base64.getEncoder().encodeToString(bytes);

            var archive = new Archive();
            archive.setContent(base64Encoded);

            archive = em.merge(archive);

            System.out.println("archive id");
            System.out.println(archive.getId());

            user.setArchiveSignatureId(archive.getId());

            // Update user entity with Base64 encoded signature
            user.setSignatureFile(base64Encoded);
            em.merge(user);

            message = "Uploaded the signature file successfully: " + file.getOriginalFilename();
            return ResponseEntity.status(HttpStatus.OK).body(new FileResponseMessage(message));
        } catch (NoSuchElementException e) {
            message = "User not found with ID: " + userId;
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new FileResponseMessage(message));
        } catch (IOException e) {
            message = "Error processing the file: " + file.getOriginalFilename();
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new FileResponseMessage(message));
        } catch (Exception e) {
            message = "Could not upload the signature file: " + file.getOriginalFilename() + ". Error: " + e.getMessage();
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new FileResponseMessage(message));
        }
    }

    @GetMapping("/download/signature/{userId}")
    public ResponseEntity<byte[]> viewUserSignature(@PathVariable("userId") Long userId) {
        try {
            var user = userRepository.findById(userId).orElseThrow(() -> new NoSuchElementException("User not found with ID: " + userId));
            String base64Signature = user.getSignatureFile();

            if (base64Signature == null || base64Signature.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            byte[] imageBytes = Base64.getDecoder().decode(base64Signature);
            return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(imageBytes);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}