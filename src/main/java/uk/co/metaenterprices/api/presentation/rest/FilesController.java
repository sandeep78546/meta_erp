package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import uk.co.metaenterprices.api.application.FilesStorageServiceImpl;
import uk.co.metaenterprices.api.domain.FileInfo;
import uk.co.metaenterprices.api.domain.FileResponseMessage;
import uk.co.metaenterprices.api.domain.repository.UserRepository;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Controller
public class FilesController {
    private final FilesStorageServiceImpl storageService;

    private final UserRepository userRepository;

    private final EntityManager em;

    public FilesController(FilesStorageServiceImpl storageService, UserRepository userRepository, EntityManager em) {
        this.storageService = storageService;
        this.userRepository = userRepository;
        this.em = em;
    }

    @Transactional
    @PostMapping("/upload/{id}")
    public ResponseEntity<FileResponseMessage> uploadFile(@RequestParam("file") MultipartFile file, @PathVariable("id") Long id) {
        String message = "";
        try {

            if (!Objects.equals(file.getContentType(), "image/jpeg")
                    && !Objects.equals(file.getContentType(), "image/png")) {
                return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new FileResponseMessage("Only JPEG and PNG files are allowed"));
            }

            var user = userRepository.findUserByIdAndActiveTrue(id);

            LocalDateTime localDateTime = LocalDateTime.now();
            String prefix = user.getUsername() + "_" + localDateTime.toEpochSecond(ZoneOffset.UTC) + "_";
            storageService.save(prefix, file);
            String fileName = prefix + file.getOriginalFilename();
            Path path = storageService.loadPath(fileName);

            String type = path.getFileName().toString().substring(fileName.lastIndexOf(".") + 1);
            String url = MvcUriComponentsBuilder
                    .fromMethodName(FilesController.class, "getFile", path.getFileName().toString()).build().toString();

            FileInfo fileInfo = new FileInfo(fileName, url, type);

            user.setPhotoUrl(fileInfo.getUrl());
            em.merge(user);
            message = "Uploaded the file successfully: " + fileName;
            return ResponseEntity.status(HttpStatus.OK).body(new FileResponseMessage(message));
        } catch (Exception e) {
            message = "Could not upload the file: " + file.getOriginalFilename() + ". Error: " + e.getMessage();
            return ResponseEntity.status(HttpStatus.EXPECTATION_FAILED).body(new FileResponseMessage(message));
        }
    }

    @GetMapping("/files")
    public ResponseEntity<List<FileInfo>> getListFiles() {
        List<FileInfo> fileInfos = storageService.loadAll().map(path -> {
            String filename = path.getFileName().toString();
            String type = path.getFileName().toString().substring(filename.lastIndexOf(".") + 1);
                    String url = MvcUriComponentsBuilder
                    .fromMethodName(FilesController.class, "getFile", path.getFileName().toString()).build().toString();

            return new FileInfo(filename, url, type);
        }).collect(Collectors.toList());

        return ResponseEntity.status(HttpStatus.OK).body(fileInfos);
    }

    @GetMapping(value = "/files/{filename:.+}", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.IMAGE_PNG_VALUE})
    @ResponseBody
    public ResponseEntity<Resource> getFile(@PathVariable String filename) {
        Resource file = storageService.load(filename);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "filename=\"" + file.getFilename() + "\"").body(file);
    }


}
