package uk.co.metaenterprices.api.domain.dto;

public record CountryCreateDto(
        String name,
        String alpha2,
        String alpha3,
        String region,
        String subRegion,
        String intermediateRegion,
        String currencyName,
        String currencyCode,
        String currencySymbol,
        Float vat,
        boolean active
) {
}