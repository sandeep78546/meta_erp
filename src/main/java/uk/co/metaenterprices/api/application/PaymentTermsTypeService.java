package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.PaymentTermsType;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.PaymentTermsTypeDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.PaymentTermsTypeRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PaymentTermsTypeService {
    
    private PaymentTermsTypeRepository paymentTermsTypeRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    
    static final Logger log = LoggerFactory.getLogger(PaymentTermsTypeService.class);

    
    public PaymentTermsTypeService (PaymentTermsTypeRepository paymentTermsTypeRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.paymentTermsTypeRepository = paymentTermsTypeRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }
    
    
    public PaymentTermsType getById(Long id) throws Exception {
        log.info("Looking for PaymentTermsType with ID {}", id);

        return paymentTermsTypeRepository.findByIdAndActiveTrue(id).orElseThrow(() -> new NoSuchElementException("PaymentTermsType not found"));
    }

    
    public List<PaymentTermsType> findAll() throws Exception {
        log.info("Find all PaymentTermsTypes");
        
        return paymentTermsTypeRepository.findAllByActiveTrue();
    }

    public PaymentTermsType create(PaymentTermsType paymentTermsType) throws Exception {
        paymentTermsType.setActive(true);
        return paymentTermsTypeRepository.save(paymentTermsType);
    }

    public PaymentTermsType update(Long id, PaymentTermsTypeDto paymentTermsTypeDetails, HttpServletRequest request) throws Exception {
        PaymentTermsType paymentTermsType = paymentTermsTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("PaymentTermsType not found for this id :: " + id));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        PaymentTermsTypeDto oldPaymentTermsTypeDto = new PaymentTermsTypeDto(paymentTermsType);
        String oldJson = mapper.writeValueAsString(oldPaymentTermsTypeDto);
        String newJson = mapper.writeValueAsString(paymentTermsTypeDetails);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, paymentTermsType.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        paymentTermsType.setDescription(paymentTermsTypeDetails.description());
        paymentTermsType.setActive(paymentTermsTypeDetails.active());

        return paymentTermsTypeRepository.save(paymentTermsType);
    }

    public void softDelete (Long id) throws Exception {
        log.info("Looking for PaymentTermsType with ID {} for deletion", id);
        PaymentTermsType paymentTermsType = paymentTermsTypeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NoSuchElementException("PaymentTermsType not found"));

        paymentTermsType.setActive(false);
        paymentTermsTypeRepository.save(paymentTermsType);
    }


}        
