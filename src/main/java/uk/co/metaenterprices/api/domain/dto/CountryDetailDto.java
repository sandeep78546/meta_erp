package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Country;

public record CountryDetailDto(
        Long id,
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
        boolean active,
        Long version
) {
    public CountryDetailDto(Country country) {
        this(
                country.getId(),
                country.getName(),
                country.getAlpha2(),
                country.getAlpha3(),
                country.getRegion(),
                country.getSubRegion(),
                country.getIntermediateRegion(),
                country.getCurrencyName(),
                country.getCurrencyCode(),
                country.getCurrencySymbol(),
                country.getVat(),
                country.isActive(),
                country.getVersion()
        );
    }
}
