package uk.co.metaenterprices.api.domain.dto;

public record CurrencyCreateDto(

        String description,
        Boolean active,
        String name,
        String symbol,
        String encodeHtmlSymbol
) {

}
