package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.enumarated.ProductCategoryEnum;

public record ProductDetailDto(
        Long id,
        String name,
        String symbol,
        String itemSpecification,
        String code,
        String baseCodeAnnexIX,
        String UOM,
        String euListOfWastes,
        Boolean active,
        String hsCode,
        ProductCategoryEnum productCategory
) {
    public ProductDetailDto(Product product) {
        this(
                product.getId(),
                product.getName(),
                product.getSymbol(),
                product.getItemSpecification(),
                product.getCode(),
                product.getBaseCodeAnnexIX(),
                product.getUOM(),
                product.getEuListOfWastes(),
                product.getActive(),
                product.getHsCode(),
                product.getProductCategory()
        );
    }
}
