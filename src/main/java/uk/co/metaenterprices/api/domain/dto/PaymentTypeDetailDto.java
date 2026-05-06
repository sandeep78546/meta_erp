package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.PaymentType;

public record PaymentTypeDetailDto(
        Long id,
        String description,
        Boolean active
) {
    public PaymentTypeDetailDto(PaymentType paymentType) {

        this(
                paymentType.getId(),
                paymentType.getDescription(),
                paymentType.getActive()
        );
    }
}
