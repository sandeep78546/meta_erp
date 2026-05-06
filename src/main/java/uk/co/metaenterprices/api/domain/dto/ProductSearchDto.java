package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Product;

public record ProductSearchDto(
        Long id,
        String name,
        String symbol,
        String code
) {
    public ProductSearchDto(Product product) {
        this(
            product.getId(),
            product.getName(),
            product.getSymbol(),
            product.getCode()
        );
    }
}
