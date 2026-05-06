package uk.co.metaenterprices.api.presentation.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.CountryService;
import uk.co.metaenterprices.api.domain.Country;
import uk.co.metaenterprices.api.domain.dto.CountryCreateDto;
import uk.co.metaenterprices.api.domain.dto.CountryDetailDto;
import uk.co.metaenterprices.api.domain.dto.CountryListDto;
import uk.co.metaenterprices.api.domain.dto.CountryUpdateDto;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;

@RestController
@RequestMapping("/countries")
@SecurityRequirement(name = "bearer-key")
public class CountryController {

    private final CountryRepository countryRepository;
    private final CountryService countryService;

    public CountryController(CountryRepository countryRepository, CountryService countryService) {
        this.countryRepository = countryRepository;
        this.countryService = countryService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody CountryCreateDto countryCreateDto, UriComponentsBuilder uriBuilder) {
        var country = new Country(countryCreateDto);
        countryRepository.save(country);
        var uri = uriBuilder.path("/countries/{id}").buildAndExpand(country.getId()).toUri();
        return ResponseEntity.created(uri).body(new CountryDetailDto(country));
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid CountryUpdateDto countryUpdateDto, HttpServletRequest request) throws JsonProcessingException {
        var country = countryRepository.getReferenceById(id);
        countryService.update(country, countryUpdateDto, request);
        return ResponseEntity.ok(new CountryDetailDto(country));
    }

    @GetMapping
    public ResponseEntity<Page<CountryListDto>> list(@PageableDefault(size = 200, sort = "name") Pageable pageable) {
        var page = countryRepository.findAll(pageable).map(CountryListDto::new);
        return ResponseEntity.ok(page);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        Country country = countryRepository.getReferenceById(id);
        country.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var country = countryRepository.getReferenceById(id);
        return ResponseEntity.ok(new CountryDetailDto(country));
    }

}
