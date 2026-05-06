package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.PaymentType;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeCreateDto;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.PaymentTypeRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PaymentTypeService {

    private final PaymentTypeRepository paymentTypeRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    static final Logger log = LoggerFactory.getLogger(PaymentTypeService.class);


    public PaymentTypeService(PaymentTypeRepository paymentTypeRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.paymentTypeRepository = paymentTypeRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }


    public PaymentType getById(Long id) throws Exception {
        log.info("Looking for PaymentType with ID {}", id);

        return paymentTypeRepository.findByIdAndActiveTrue(id).orElseThrow(() -> new NoSuchElementException("PaymentType not found"));
    }


    public List<PaymentType> findAll() throws Exception {
        log.info("Find all PaymentTypes");

        return paymentTypeRepository.findAllByActiveTrue();
    }

    public PaymentType createPaymentType(PaymentTypeCreateDto paymentTypeCreateDto) {
        PaymentType paymentType = new PaymentType();
        paymentType.setActive(true);
        paymentType.setDescription(paymentTypeCreateDto.description());
        return paymentTypeRepository.save(paymentType);
    }

    public PaymentType updatePaymentType(Long id, PaymentTypeUpdateDto paymentTypeUpdateDto, HttpServletRequest request) throws NoSuchElementException, JsonProcessingException {
        PaymentType existingPaymentType = paymentTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("PaymentType not found with id " + id));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        PaymentTypeUpdateDto oldPaymentTypeUpdateDto = new PaymentTypeUpdateDto(existingPaymentType);
        String oldJson = mapper.writeValueAsString(oldPaymentTypeUpdateDto);
        String newJson = mapper.writeValueAsString(paymentTypeUpdateDto);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, existingPaymentType.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        existingPaymentType.setDescription(paymentTypeUpdateDto.description());
        existingPaymentType.setActive(paymentTypeUpdateDto.active());
        return paymentTypeRepository.save(existingPaymentType);
    }

    public void deletePaymentType(Long id) throws NoSuchElementException {
        PaymentType paymentType = paymentTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("PaymentType not found with id " + id));
        paymentType.setActive(false);
        paymentTypeRepository.save(paymentType);
    }
}        
