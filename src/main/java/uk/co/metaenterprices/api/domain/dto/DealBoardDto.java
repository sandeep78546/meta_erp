package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contact;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.DealProduct;
import uk.co.metaenterprices.api.domain.enumarated.DealPaymentStatusEnum;

import java.time.LocalDateTime;
import java.util.List;

public record DealBoardDto(
        Long id,
        Contact contact,
        Long metaCompanyId,
        String metaCompanyName,
        List<DealProduct> products,
        DealPaymentStatusEnum paymentStatus

) {

    public DealBoardDto(Deal deal) {

        this(deal.getId(), deal.getContact(), deal.getMetaCompany().getId(), deal.getMetaCompany().getName(), deal.getProducts(), deal.getPaymentStatus() );
    }


}