package uk.co.metaenterprices.api.presentation.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.metaenterprices.api.domain.dto.ProductDetailDto;
import uk.co.metaenterprices.api.domain.repository.ProductContractRepository;
import uk.co.metaenterprices.api.domain.repository.ProductRepository;

@RestController
@RequestMapping("/productcontract")
public class ProductContractController {

    private final ProductRepository productRepository;

    private final ProductContractRepository productContractRepository;

    public ProductContractController(ProductRepository productRepository, ProductContractRepository productContractRepository) {
        this.productRepository = productRepository;
        this.productContractRepository = productContractRepository;
    }

    @GetMapping("/{id}")
    public ResponseEntity detail(@PathVariable("id") Long id) {
        var productcontract = productContractRepository.getReferenceById(id);
        var product = productRepository.findById(productcontract.getProduct().getId()).get();
        return ResponseEntity.ok(new ProductDetailDto(product));
    }
}
