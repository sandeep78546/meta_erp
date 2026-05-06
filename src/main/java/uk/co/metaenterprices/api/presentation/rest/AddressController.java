package uk.co.metaenterprices.api.presentation.rest;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.dto.AddressCreateDto;
import uk.co.metaenterprices.api.domain.dto.AddressDetailDto;
import uk.co.metaenterprices.api.domain.dto.AddressListDto;
import uk.co.metaenterprices.api.domain.dto.AddressUpdateDto;
import uk.co.metaenterprices.api.domain.repository.AddressRepository;

@RestController
@RequestMapping("/addresses")
public class AddressController {

    private final AddressRepository addressRepository;

    public AddressController(AddressRepository addressRepository) {
        this.addressRepository = addressRepository;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid AddressCreateDto addressCreateDto, UriComponentsBuilder uriBuilder) {
        var address = new Address(addressCreateDto);
        addressRepository.save(address);
        var uri = uriBuilder.path("/addresses/{id}").buildAndExpand(address.getId()).toUri();
        return ResponseEntity.created(uri).body(new AddressDetailDto(address));
    }

    @GetMapping
    public ResponseEntity<Page<AddressListDto>> list(Pageable pageable) {
        var page = addressRepository.findAllByActiveTrue(pageable).map(AddressListDto::new);
        return ResponseEntity.ok(page);
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid AddressUpdateDto addressUpdateDto) {
        var address = addressRepository.getReferenceById(id);
        address.updateInfo(addressUpdateDto);
        return ResponseEntity.ok(new AddressDetailDto(address));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        Address address = addressRepository.getReferenceById(id);
        address.setActive(false);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var address = addressRepository.getReferenceById(id);
        return ResponseEntity.ok(new AddressDetailDto(address));
    }
}
