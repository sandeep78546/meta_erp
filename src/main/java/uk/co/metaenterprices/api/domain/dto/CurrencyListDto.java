package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Currency;

public record CurrencyListDto(
        Long id,
        String description,
        Boolean active
) {
    public CurrencyListDto(Currency currency) {

        this(
                currency.getId(),
                currency.getDescription(),
                currency.getActive()
        );
    }
}
