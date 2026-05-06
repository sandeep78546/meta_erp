package uk.co.metaenterprices.api.presentation.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.ContactService;
import uk.co.metaenterprices.api.domain.Contact;
import uk.co.metaenterprices.api.domain.dto.*;
import uk.co.metaenterprices.api.domain.repository.ContactRepository;

@RestController
@RequestMapping("/contacts")
@SecurityRequirement(name = "bearer-key")
public class ContactController {

    private final ContactRepository contactRepository;

    private final ContactService contactService;

    private final EntityManager em;

    public ContactController(ContactRepository contactRepository, ContactService contactService, EntityManager em) {
        this.contactRepository = contactRepository;
        this.contactService = contactService;
        this.em = em;
    }

    @PostMapping
    public ResponseEntity create(@RequestBody @Valid ContactCreateDto contactCreateDto, UriComponentsBuilder uriBuilder, HttpServletRequest request) {

        Contact contact = contactService.create(contactCreateDto, request);

        var uri = uriBuilder.path("/contacts/{id}").buildAndExpand(contact.getId()).toUri();
        return ResponseEntity.created(uri).body(new ContactDetailDto(contact));
    }

    @GetMapping
    public ResponseEntity<Page<ContactListDto>> list(Pageable pageable, String filter, String name) {
        Page page = null;
        if(filter != null && filter != "") {
            page = contactRepository.searchWithFilter(pageable, filter).map(ContactListDto::new);
        } else if(name != null && name != ""){
            page = contactRepository.searchByName(pageable, name).map(ContactListDto::new);
        } else {
            page = contactRepository.findAllByActiveTrue(pageable).map(ContactListDto::new);
        }
        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid ContactUpdateDto contactUpdateDto, HttpServletRequest request) throws JsonProcessingException {
        Contact contact = contactRepository.getReferenceById(id);
        contactService.update(contact, contactUpdateDto, request);
        return ResponseEntity.ok(new ContactSearchDto(contact));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity delete(@PathVariable("id") Long id, HttpServletRequest request) {
        contactService.delete(id, request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContactDetailDto> detail(@PathVariable("id") Long id) {
        var contact = contactRepository.findById(id).get();
        return ResponseEntity.ok(new ContactDetailDto(contact));
    }

}
