package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.CreditDebitType;

public record CreditDebitTypeDto(
        Long id,
        String description,
        Boolean active
) {
    public CreditDebitTypeDto(CreditDebitType creditDebitType) {
        this(creditDebitType.getId(), creditDebitType.getDescription(), creditDebitType.getActive());
    }
}
