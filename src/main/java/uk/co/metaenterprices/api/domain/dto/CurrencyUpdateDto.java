package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Currency;

public record CurrencyUpdateDto(
        Long id,
        String description,
        Boolean active,
        String name,
        String symbol,
        String encodeHtmlSymbol
) {
    public CurrencyUpdateDto(Currency currency) {
        this(currency.getId(), currency.getDescription(), currency.getActive(), currency.getName(), currency.getSymbol(), currency.getEncodeHtmlSymbol());
    }
}
