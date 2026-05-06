package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import uk.co.metaenterprices.api.application.ArchiveService;
import uk.co.metaenterprices.api.application.GeneratedFileService;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.GeneratedFile;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ArchiveRepository;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.UserRepository;
import uk.co.metaenterprices.api.infra.log.Log;
import uk.co.metaenterprices.api.infra.log.LogDetailedListDto;
import uk.co.metaenterprices.api.infra.log.LogRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@RestController
@RequestMapping("/logs")
public class LogController {

    private final LogRepository logRepository;

    private final UserRepository userRepository;
    private final ContractRepository contractRepository;
    private final GeneratedFileService generatedFileService;
    private final ArchiveRepository archiveRepository;
    private final ArchiveService archiveService;

    public LogController(LogRepository logRepository, UserRepository userRepository, EntityManager em, ContractRepository contractRepository, GeneratedFileService generatedFileService, ArchiveRepository archiveRepository, ArchiveService archiveService) {
        this.logRepository = logRepository;
        this.userRepository = userRepository;
        this.contractRepository = contractRepository;
        this.generatedFileService = generatedFileService;
        this.archiveRepository = archiveRepository;
        this.archiveService = archiveService;
    }

    @GetMapping
    public ResponseEntity<Page<LogDetailedListDto>> list() {

        var logs = logRepository.findAllLogs();
        List<LogDetailedListDto> logsList = new ArrayList<>();
        logs.forEach(l -> {
            var user = userRepository.getReferenceById(l.getUserId());
            logsList.add(new LogDetailedListDto(
                    l.getId(),
                    l.getModule(),
                    l.getDataId(),
                    l.getAction(),
                    l.getModule() != ModuleEnum.GENERATED_FILE ? l.getHistory() : null,
                    l.getDateTime().toEpochSecond(ZoneOffset.UTC),
                    user.getId(),
                    user.getDisplayName(),
                    user.getPhotoUrl()
                    ));
        });

        Page<LogDetailedListDto> page = new PageImpl<>(logsList);

        return ResponseEntity.ok(page);
    }
/*
    @GetMapping("/module/{module}/registry/{id}")
    public ResponseEntity<Page<LogDetailedListDto>> list(@PathVariable("module") ModuleEnum module, @PathVariable("id") Long id) {

        var logs = logRepository.findByModuleAAndDataId(module, id);
        List<LogDetailedListDto> logsList = new ArrayList<>();
        logs.forEach(l -> {
            var user = userRepository.getReferenceById(l.getUserId());
            logsList.add(new LogDetailedListDto(
                    l.getId(),
                    l.getModule(),
                    l.getDataId(),
                    l.getAction(),
                    l.getHistory(),
                    l.getDateTime().toEpochSecond(ZoneOffset.UTC),
                    user.getId(),
                    user.getDisplayName(),
                    user.getPhotoUrl()
            ));
        });

        Page<LogDetailedListDto> page = new PageImpl<>(logsList);

        return ResponseEntity.ok(page);
    }*/

    @GetMapping("/module/{module}/registry/{id}")
    public ResponseEntity<Page<LogDetailedListDto>> list(@PathVariable("module") ModuleEnum module, @PathVariable("id") Long id) {

        var logs = logRepository.findByModuleAndDataId(module, id);
        List<LogDetailedListDto> logsList = new ArrayList<>();
        logs.forEach(l -> {
            var user = userRepository.getReferenceById(l.getUserId());
            String history = l.getHistory();

            if (l.getModule() == ModuleEnum.GENERATED_FILE) {
                JSONObject historyJson = new JSONObject(history);
                historyJson.remove("content");
                history = historyJson.toString();
            }

            logsList.add(new LogDetailedListDto(
                    l.getId(),
                    l.getModule(),
                    l.getDataId(),
                    l.getAction(),
                    history,
                    l.getDateTime().toEpochSecond(ZoneOffset.UTC),
                    user.getId(),
                    user.getDisplayName(),
                    user.getPhotoUrl()
            ));
        });

        Page<LogDetailedListDto> page = new PageImpl<>(logsList);

        return ResponseEntity.ok(page);
    }


    @GetMapping("/generatedfile/{id}")
    public ResponseEntity<byte[]> downloadFileFromHistory(@PathVariable("id") Long id) {
        Log log = logRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Log not found"));

        if (log.getModule() != ModuleEnum.GENERATED_FILE) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not a generated file");
        }

        GeneratedFile generatedFile = createGeneratedFileFromHistory(log.getHistory());

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=" + generatedFile.getName() + ".pdf");
        headers.setContentDispositionFormData(generatedFile.getName() + ".pdf", generatedFile.getName() + ".pdf");

        Path filePath = Paths.get(getDirectoryName(generatedFile), generatedFile.getName() + ".pdf");

        try {
            byte[] contents = Files.readAllBytes(filePath);
            return ResponseEntity.ok()
                    .headers(headers)
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(contents);
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "File reading failed", e);
        }
    }

    private GeneratedFile createGeneratedFileFromHistory(String history) {
        JSONObject historyJson = new JSONObject(history);
        GeneratedFile generatedFile = new GeneratedFile();
        Contract contract = contractRepository.getReferenceById(historyJson.getLong("contractId"));
        generatedFile.setContract(contract);
        generatedFile.setName(historyJson.getString("name"));
        generatedFile.setContent(historyJson.getString("content"));

        generatedFile.setContent(archiveService.populateBase64inHtml(generatedFile.getContent()));

        generatedFileService.writeFile(generatedFile);

        if (generatedFile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Generated file not found");
        }
        return generatedFile;
    }

    private String getDirectoryName(GeneratedFile generatedFile) {
        String PATH = System.getProperty("user.dir") + "/documents/";
        if (generatedFile.getContract() != null) {
            return PATH.concat(generatedFile.getContract().getOrderCode());
        } else if (generatedFile.getOffer() != null) {
            return PATH.concat(generatedFile.getOffer().getOrderCode());
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No associated contract or offer found");
        }
    }


    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {

        var log = logRepository.getReferenceById(id);
        return ResponseEntity.ok(log);
    }
}
