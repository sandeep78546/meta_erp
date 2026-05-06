package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.co.metaenterprices.api.application.TOTPService;
import uk.co.metaenterprices.api.domain.repository.UserRepository;

@RestController
@RequiredArgsConstructor
@RequestMapping("/totp")
public class TOTPController {

    private UserRepository userRepository;
    private EntityManager em;

    private TOTPService totpService;

    @Autowired
    public TOTPController(UserRepository userRepository, TOTPService totpService, EntityManager em) {
        this.userRepository = userRepository;
        this.totpService = totpService;
        this.em = em;
    }

    @GetMapping("/{id}")
    public ResponseEntity getQrCode(@PathVariable("id") Long id) {
        var user = userRepository.getReferenceById(id);
        String url = totpService.generateQRUrl(user);

        return ResponseEntity.ok(url);
    }

    @Transactional
    @PostMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid String code) {
        var user = userRepository.getReferenceById(id);
        if(totpService.validate(user, code)){
            return ResponseEntity.ok("success");
        }
        return ResponseEntity.badRequest().build();
    }


}