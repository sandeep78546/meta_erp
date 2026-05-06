package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.domain.Stage;
import uk.co.metaenterprices.api.domain.dto.StageCreateDto;
import uk.co.metaenterprices.api.domain.dto.StageDetailDto;
import uk.co.metaenterprices.api.domain.dto.StageListDto;
import uk.co.metaenterprices.api.domain.dto.StageUpdateDto;
import uk.co.metaenterprices.api.domain.repository.StageRepository;


@RestController
@RequestMapping("/stages")
public class StageController {

    private final StageRepository stageRepository;

    private final EntityManager em;

    public StageController(StageRepository stageRepository, EntityManager em) {
        this.stageRepository = stageRepository;
        this.em = em;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid StageCreateDto stageCreateDto, UriComponentsBuilder uriBuilder) {
        var stage = new Stage(stageCreateDto);
        em.persist(stage);
        var uri = uriBuilder.path("/stages/{id}").buildAndExpand(stage.getId()).toUri();
        return ResponseEntity.created(uri).body(new StageDetailDto(stage));
    }
    @GetMapping
        public ResponseEntity<Page<StageListDto>> list(Pageable pageable) {
        var page = stageRepository.findAllByActiveTrue(pageable).map(StageListDto::new);
        return ResponseEntity.ok(page);
    }

  @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid StageUpdateDto stageUpdateDto) {
        var stage = stageRepository.getReferenceById(id);
        stage.updateInfo(stageUpdateDto);
        em.merge(stage);
        return ResponseEntity.ok(new StageDetailDto(stage));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var stage = stageRepository.getReferenceById(id);
        stage.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var stage = stageRepository.getReferenceById(id);
        return ResponseEntity.ok(new StageDetailDto(stage));
    }

}
