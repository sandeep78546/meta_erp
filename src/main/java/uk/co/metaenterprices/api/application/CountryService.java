package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Country;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.CountryUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

@Service
public class CountryService {

    private final CountryRepository countryRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    public CountryService(CountryRepository countryRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.countryRepository = countryRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }


    @Transactional
    public void update(Country country, CountryUpdateDto countryUpdateDto, HttpServletRequest request) throws JsonProcessingException {

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        CountryUpdateDto oldCountryUpdateDto = new CountryUpdateDto(country);
        String oldJson = mapper.writeValueAsString(oldCountryUpdateDto);
        String newJson = mapper.writeValueAsString(countryUpdateDto);

        logService.register(ModuleEnum.COUNTRY, country.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson, ModuleEnum.COUNTRY.toString()).toString());

        country.updateInfo(countryUpdateDto);
    }

}
