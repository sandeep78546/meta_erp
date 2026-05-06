package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.BuyerContract;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.SellerContract;
import uk.co.metaenterprices.api.domain.enumarated.PricingTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ProductContractStatusEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DealProductBoardDto(
        Long id,
        Double quantity,
        Long associatedContractId
) {
}
