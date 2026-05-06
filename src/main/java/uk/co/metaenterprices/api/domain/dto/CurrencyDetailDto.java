package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Currency;

public record CurrencyDetailDto(
        Long id,
        String description,
        Boolean active,
        String name,
        String symbol
) {
    public CurrencyDetailDto(Currency currency) {

        this(
                currency.getId(),
                currency.getDescription(),
                currency.getActive(),
                currency.getName(),
                currency.getSymbol()
        );
    }
}
