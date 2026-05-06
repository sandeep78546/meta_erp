package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.BuyerContract;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.SellerContract;
import uk.co.metaenterprices.api.domain.enumarated.PricingTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ProductContractStatusEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DealProductDto(
        Long id,
        Deal deal,
        Product product,
        ProductContractStatusEnum status,
        String description,
        Double quantity,
        String uom,
        Double netWeight,
        Double grossWeight,
        String priceDescription,
        BigDecimal totalPrice,
        LocalDateTime startDate,
        LocalDateTime endDate,
        BigDecimal lmePrice,
        Float lmePricePercentage,
        String euListOfWastes,
        String itemSpecification,
        String itemDescription,
        Long contract,
        BuyerContract buyerContract,
        SellerContract sellerContract,
        Double quantityCollected,
        Double quantityShipped,
        Double quantityReceived,
        PricingTypeEnum pricingType,
        Double rate,
        Double premium,
        String addDescription,
        String quality,
        String packing,
        Long associatedContractId,
        String contractOrderCode
) {
}
