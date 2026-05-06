package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.PaymentType;

public record PaymentTypeListDto(
        Long id,
        String description,
        Boolean active
) {
    public PaymentTypeListDto(PaymentType paymentType) {

        this(
                paymentType.getId(),
                paymentType.getDescription(),
                paymentType.getActive()
        );
    }
}
