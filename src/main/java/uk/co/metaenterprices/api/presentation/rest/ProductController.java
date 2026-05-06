package uk.co.metaenterprices.api.presentation.rest;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.ProductService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.dto.ProductCreateDto;
import uk.co.metaenterprices.api.domain.dto.ProductDetailDto;
import uk.co.metaenterprices.api.domain.dto.ProductListDto;
import uk.co.metaenterprices.api.domain.dto.ProductUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ProductRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;
import uk.co.metaenterprices.api.infra.security.token.TokenService;

@RestController
@RequestMapping("/products")
@SecurityRequirement(name = "bearer-key")
public class ProductController {

    private final ProductRepository productRepository;

    private final ProductService productService;

    private final LogService logService;

    private final TokenService tokenService;

    private final UserService userService;

    public ProductController(ProductRepository productRepository, ProductService productService, LogService logService, TokenService tokenService, UserService userService) {
        this.productRepository = productRepository;
        this.productService = productService;
        this.logService = logService;
        this.tokenService = tokenService;
        this.userService = userService;
    }


    @PostMapping
    @Transactional
    public ResponseEntity create(@RequestBody @Valid ProductCreateDto productCreateDto, UriComponentsBuilder uriBuilder, HttpServletRequest request) {
        var product = new Product(productCreateDto);
        productRepository.save(product);
        var user = userService.findUserByToken(request);
        logService.register(ModuleEnum.PRODUCT, product.getId(), user.getId(), LogActionEnum.CREATED, "");
        var uri = uriBuilder.path("/products/{id}").buildAndExpand(product.getId()).toUri();
        return ResponseEntity.created(uri).body(new ProductDetailDto(product));
    }

    @GetMapping
    public ResponseEntity<Page<ProductListDto>> list(Pageable pageable) {
        var page = productRepository.findAllByActiveTrue(pageable).map(ProductListDto::new);
        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDetailDto> update(@PathVariable("id") Long id, @RequestBody @Valid ProductUpdateDto productUpdateDto, HttpServletRequest request) throws JsonProcessingException {
        var product = productRepository.getReferenceById(id);
        productService.update(product, productUpdateDto, request);
        return ResponseEntity.ok(new ProductDetailDto(product));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity delete(@PathVariable("id") Long id, HttpServletRequest request) {
        var product = productRepository.getReferenceById(id);
        product.setActive(false);
        var user = userService.findUserByToken(request);
        logService.register(ModuleEnum.PRODUCT, product.getId(), user.getId(), LogActionEnum.DELETED, "");
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var product = productRepository.getReferenceById(id);
        return ResponseEntity.ok(new ProductDetailDto(product));
    }
}
