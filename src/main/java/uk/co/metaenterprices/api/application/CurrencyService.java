package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Currency;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.CurrencyCreateDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyDetailDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyListDto;
import uk.co.metaenterprices.api.domain.dto.CurrencyUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.CurrencyRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CurrencyService {

    private final CurrencyRepository currencyRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    static final Logger log = LoggerFactory.getLogger(CurrencyService.class);


    public CurrencyService (CurrencyRepository currencyRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.currencyRepository = currencyRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }


    public Currency getById(Long id) throws Exception {
        log.info("Looking for Currency with ID {}", id);

        return currencyRepository.findByIdAndActiveTrue(id).orElseThrow(() -> new NoSuchElementException("Currency not found"));
    }


    public List<Currency> findAll() throws Exception {
        log.info("Find all currencies");

        return currencyRepository.findAllByActiveTrue();
    }

    public CurrencyDetailDto createCurrency(CurrencyCreateDto createDto) {
        Currency currency = new Currency();
        currency.setName(createDto.name());
        currency.setSymbol(createDto.symbol());
        currency.setDescription(createDto.description());
        currency.setEncodeHtmlSymbol(createDto.encodeHtmlSymbol());
        currency.setActive(true);
        Currency savedCurrency = currencyRepository.save(currency);
        return new CurrencyDetailDto(savedCurrency.getId(), savedCurrency.getDescription(), savedCurrency.getActive(), savedCurrency.getName(), savedCurrency.getSymbol());
    }

    public CurrencyDetailDto updateCurrency(Long id, CurrencyUpdateDto updateDto, HttpServletRequest request) throws Exception {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Currency not found with ID: " + id));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        CurrencyUpdateDto oldCurrencyUpdateDto = new CurrencyUpdateDto(currency);
        String oldJson = mapper.writeValueAsString(oldCurrencyUpdateDto);
        String newJson = mapper.writeValueAsString(updateDto);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, currency.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        currency.setName(updateDto.name());
        currency.setSymbol(updateDto.symbol());
        currency.setDescription(updateDto.description());
        currency.setEncodeHtmlSymbol(updateDto.encodeHtmlSymbol());
        if( updateDto.active() != null) {
            currency.setActive(updateDto.active());
        }

        Currency updatedCurrency = currencyRepository.save(currency);
        return new CurrencyDetailDto(updatedCurrency.getId(), updatedCurrency.getDescription(), updatedCurrency.getActive(), updatedCurrency.getName(), updatedCurrency.getSymbol());
    }

    public void deleteCurrency(Long id) {
        Currency currency = currencyRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Currency not found with ID: " + id));

        currency.setActive(false); // Assuming 'active' is the field indicating if the currency is deleted.
        currencyRepository.save(currency);
        log.info("Soft deleted currency with ID: {}", id);
    }

    public Page<CurrencyListDto> findAllActiveCurrencies(Pageable pageable) {
        log.info("Fetching all active currencies with pagination");
        Page<Currency> currencyPage = currencyRepository.findAllCurrenciesByActiveTrue(pageable);
        return currencyPage.map(currency -> new CurrencyListDto(currency.getId(), currency.getDescription(), currency.getActive()));
    }
}
