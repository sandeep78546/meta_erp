package uk.co.metaenterprices.api.presentation.rest;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.co.metaenterprices.api.application.MetalPriceService;

@RestController
@RequestMapping("/metalprice")
public class MetalPriceController {

    private final MetalPriceService metalPriceService;

    public MetalPriceController(MetalPriceService metalPriceService) {
        this.metalPriceService = metalPriceService;
    }

    @Cacheable(value = "price")
    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> getPrice() {
        return ResponseEntity.ok(metalPriceService.metalPrice());
    }

}
