package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.enumarated.ProductCategoryEnum;

public record ProductCreateDto(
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
}
