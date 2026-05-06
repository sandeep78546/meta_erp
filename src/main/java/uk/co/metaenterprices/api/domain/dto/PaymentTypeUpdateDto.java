package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.PaymentType;

public record PaymentTypeUpdateDto(
        Long id,
        String description,
        Boolean active
) {
    public PaymentTypeUpdateDto(PaymentType paymentType) {
        this(paymentType.getId(), paymentType.getDescription(), paymentType.getActive());
    }
}
