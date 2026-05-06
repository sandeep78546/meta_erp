package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.enumarated.ProductCategoryEnum;

public record ProductUpdateDto(
        Long id,
        String name,
        String symbol,
        String code,
        String baseCodeAnnexIX,
        String itemSpecification,
        String UOM,
        String euListOfWastes,
        Boolean active,
        String hsCode,
        ProductCategoryEnum productCategory
) {
    public ProductUpdateDto(Product product) {
        this(
                product.getId(),
                product.getName(),
                product.getSymbol(),
                product.getCode(),
                product.getBaseCodeAnnexIX(),
                product.getItemSpecification(),
                product.getUOM(),
                product.getEuListOfWastes(),
                product.getActive(),
                product.getHsCode(),
                product.getProductCategory()
        );
    }
}
