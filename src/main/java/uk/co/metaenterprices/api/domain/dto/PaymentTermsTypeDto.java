package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.PaymentTermsType;

public record PaymentTermsTypeDto(
        Long id,
        String description,
        Boolean active
) {
    public PaymentTermsTypeDto(PaymentTermsType paymentTermsType) {
        this(paymentTermsType.getId(), paymentTermsType.getDescription(), paymentTermsType.getActive());
    }
}
