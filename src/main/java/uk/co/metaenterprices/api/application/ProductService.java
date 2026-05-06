package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.ProductUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

@Service
public class ProductService {

    private final UserService userService;

    private final LogService logService;

    private final JsonComparatorService jsonComparatorService;

    private final EntityManager em;

    public ProductService(UserService userService, LogService logService, JsonComparatorService jsonComparatorService, EntityManager em) {
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.em = em;
    }


    @Transactional
    public void update (Product product, ProductUpdateDto productUpdateDto, HttpServletRequest request) throws JsonProcessingException {

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        ProductUpdateDto oldProductUpdateDto = new ProductUpdateDto(product);
        String oldJson = mapper.writeValueAsString(oldProductUpdateDto);
        String newJson = mapper.writeValueAsString(productUpdateDto);

        logService.register(ModuleEnum.PRODUCT, product.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        product.updateInfo(productUpdateDto);
        em.persist(product);

    }
}
