package uk.co.metaenterprices.api.presentation.rest;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.domain.Type;
import uk.co.metaenterprices.api.domain.dto.TypeCreateDto;
import uk.co.metaenterprices.api.domain.dto.TypeDetailDto;
import uk.co.metaenterprices.api.domain.dto.TypeListDto;
import uk.co.metaenterprices.api.domain.dto.TypeUpdateDto;
import uk.co.metaenterprices.api.domain.repository.TypeRepository;

@RestController
@RequestMapping("/types")
public class TypeController {

    private final TypeRepository typeRepository;

    public TypeController(TypeRepository typeRepository) {
        this.typeRepository = typeRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<TypeDetailDto> create(@RequestBody @Valid TypeCreateDto typeCreateDto, UriComponentsBuilder uriBuilder) {
        Type type = new Type(typeCreateDto);
        typeRepository.save(type);
        var uri = uriBuilder.path("/types/{id}").buildAndExpand(type.getId()).toUri();
        return ResponseEntity.created(uri).body(new TypeDetailDto(type));
    }

    @GetMapping
    public ResponseEntity<Page<TypeListDto>> list(Pageable pageable) {
        Page<TypeListDto> page = typeRepository.findAllByActiveTrue(pageable).map(TypeListDto::new);
        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TypeDetailDto> detail(@PathVariable("id") Long id) {
        Type type = typeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type not found")); // Consider using a more specific exception
        return ResponseEntity.ok(new TypeDetailDto(type));
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity<TypeDetailDto> update(@PathVariable("id") Long id, @RequestBody @Valid TypeUpdateDto typeUpdateDto) {
        Type type = typeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type not found"));
        type.updateInfo(typeUpdateDto);
        type = typeRepository.save(type);
        return ResponseEntity.ok(new TypeDetailDto(type));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        Type type = typeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Type not found"));
        type.setActive(false);
        typeRepository.save(type);
        return ResponseEntity.noContent().build();
    }


}
