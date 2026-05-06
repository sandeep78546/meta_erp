package uk.co.metaenterprices.api.presentation.rest;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.metaenterprices.api.domain.Language;
import uk.co.metaenterprices.api.domain.repository.LanguageRepository;

@RestController
@RequestMapping("/languages")
public class LanguageController {

    private final LanguageRepository languageRepository;

    public LanguageController(LanguageRepository languageRepository) {
        this.languageRepository = languageRepository;
    }

    @GetMapping
    public ResponseEntity<Page<Language>> list(@PageableDefault(size = 200, sort = "name") Pageable pageable) {
        Page<Language> page = languageRepository.findAllByActiveTrue(pageable);
        return ResponseEntity.ok(page);
    }

}
