package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.domain.AccessGroup;
import uk.co.metaenterprices.api.domain.dto.AccessGroupCreateDto;
import uk.co.metaenterprices.api.domain.dto.AccessGroupDetailDto;
import uk.co.metaenterprices.api.domain.dto.AccessGroupListDto;
import uk.co.metaenterprices.api.domain.dto.AccessGroupUpdateDto;
import uk.co.metaenterprices.api.domain.repository.AccessGroupRepository;

@RestController
@RequestMapping("/accessgroup")
public class AccessGroupController {

    private final AccessGroupRepository accessGroupRepository;

    private final EntityManager em;

    public AccessGroupController(AccessGroupRepository accessGroupRepository, EntityManager em) {
        this.accessGroupRepository = accessGroupRepository;
        this.em = em;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid AccessGroupCreateDto accessGroupCreateDto, UriComponentsBuilder uriBuilder) {
        var accessGroup = new AccessGroup(accessGroupCreateDto);
        em.persist(accessGroup);
        var uri = uriBuilder.path("/companies/{id}").buildAndExpand(accessGroup.getId()).toUri();
        return ResponseEntity.created(uri).body(new AccessGroupDetailDto(accessGroup));
    }

    @GetMapping
    public ResponseEntity<Page<AccessGroupListDto>> list(Pageable pageable) {
        var page = accessGroupRepository.findAllByActiveTrue(pageable).map(AccessGroupListDto::new);
        return ResponseEntity.ok(page);
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid AccessGroupUpdateDto accessGroupUpdateDto) {
        var accessGroup = accessGroupRepository.getReferenceById(id);
        accessGroup.updateInfo(accessGroupUpdateDto);
        em.merge(accessGroup);
        return ResponseEntity.ok(new AccessGroupDetailDto(accessGroup));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var accessGroup = accessGroupRepository.getReferenceById(id);
        accessGroup.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var accessGroup = accessGroupRepository.getReferenceById(id);
        return ResponseEntity.ok(new AccessGroupDetailDto(accessGroup));
    }

}
