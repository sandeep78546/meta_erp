package uk.co.metaenterprices.api.presentation.rest;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.ModelService;
import uk.co.metaenterprices.api.domain.Access;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Model;
import uk.co.metaenterprices.api.domain.Permission;
import uk.co.metaenterprices.api.domain.dto.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.ModelRepository;
import uk.co.metaenterprices.api.domain.repository.UserRepository;
import uk.co.metaenterprices.api.infra.security.token.TokenService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@RestController
@RequestMapping("/models")
public class ModelController {

    private final ModelRepository modelRepository;

    private final ModelService modelService;

    private final UserRepository userRepository;

    private final ContractRepository contractRepository;

    private final TokenService tokenService;

    private final EntityManager em;

    public ModelController(ModelRepository modelRepository, ModelService modelService, UserRepository userRepository, TokenService tokenService, EntityManager em, ContractRepository contractRepository) {
        this.modelRepository = modelRepository;
        this.modelService = modelService;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.contractRepository = contractRepository;
        this.em = em;
    }

    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid ModelCreateDto modelCreateDto, UriComponentsBuilder uriBuilder) {
        var model = new Model(modelCreateDto);
        em.persist(model);
        var uri = uriBuilder.path("/models/{id}").buildAndExpand(model.getId()).toUri();
        return ResponseEntity.created(uri).body(new ModelDetailDto(model));
    }

    @GetMapping
    public ResponseEntity<Page<ModelListDto>> list(Pageable pageable) {
        var page = modelRepository.findAllByActiveTrue(pageable).map(ModelListDto::new);
        return ResponseEntity.ok(page);
    }

    @Transactional
    @PutMapping("/{id}")
    public ResponseEntity update(@PathVariable("id") Long id, @RequestBody @Valid ModelUpdateDto modelUpdateDto) {
        var model = modelRepository.getReferenceById(id);
        model.updateInfo(modelUpdateDto);
        em.merge(model);
        return ResponseEntity.ok(new ModelDetailDto(model));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id) {
        var model = modelRepository.getReferenceById(id);
        model.setActive(false);
        em.merge(model);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var model = modelRepository.findWithStagesAndContractsByActiveTrue(id);
        return ResponseEntity.ok(new ModelDetailDto(model));
    }

    @GetMapping(value = "/withpermissions/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity detail(@PathVariable("id") Long id, HttpServletRequest request, HttpServletResponse response) throws Exception {

        var tokenJWT = tokenService.retrieveToken(request);
        var subject = tokenService.getSubject(tokenJWT);
        var user = userRepository.findUserByUsername(subject);
        var model = modelRepository.findWithStagesAndContractsByActiveTrue(id);
        // CREATE INDEX contracts_status_IDX USING BTREE ON metaerp.contracts (status);
        List<ContractBoardDto> contracts = contractRepository.findOpenContractsFastest(ContractStatusEnum.OPEN);

        return ResponseEntity.ok(modelService.buildModelJson(model, user, contracts).toString());
    }

}
