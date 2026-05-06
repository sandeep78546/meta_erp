package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.CreditDebitType;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.CreditDebitTypeDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.CreditDebitTypeRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CreditDebitTypeService {

    private CreditDebitTypeRepository creditDebitTypeRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    static final Logger log = LoggerFactory.getLogger(CreditDebitTypeService.class);


    public CreditDebitTypeService(CreditDebitTypeRepository creditDebitTypeRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.creditDebitTypeRepository = creditDebitTypeRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }
    
    
    public CreditDebitType getById(Long id) throws Exception {
        log.info("Looking for CreditDebitType with ID {}", id);

        return creditDebitTypeRepository.findByIdAndActiveTrue(id).orElseThrow(() -> new NoSuchElementException("PackType not found"));
    }

    
    public List<CreditDebitType> findAll() throws Exception {
        log.info("Find all CreditDebitTypes");
        
        return creditDebitTypeRepository.findAllByActiveTrue();
    }

    public CreditDebitType create(CreditDebitType packType) throws Exception {
        packType.setActive(true);
        return creditDebitTypeRepository.save(packType);
    }

    public CreditDebitType update(Long id, CreditDebitTypeDto creditDebitTypeDetails, HttpServletRequest request) throws Exception {
        CreditDebitType creditDebitType = creditDebitTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("CreditDebitType not found for this id :: " + id));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        CreditDebitTypeDto oldCreditDebitTypeDto = new CreditDebitTypeDto(creditDebitType);
        String oldJson = mapper.writeValueAsString(oldCreditDebitTypeDto);
        String newJson = mapper.writeValueAsString(creditDebitTypeDetails);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, creditDebitType.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        creditDebitType.setDescription(creditDebitTypeDetails.description());
        creditDebitType.setActive(creditDebitTypeDetails.active());

        return creditDebitTypeRepository.save(creditDebitType);
    }

    public void delete (Long id) throws Exception {
        log.info("Looking for CreditDebitType with ID {} for deletion", id);
        CreditDebitType type = creditDebitTypeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NoSuchElementException("CreditDebitType not found"));
        creditDebitTypeRepository.delete(type);
    }

    
}        
