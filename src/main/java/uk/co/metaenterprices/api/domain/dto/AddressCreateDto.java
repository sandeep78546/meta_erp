package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Representative;

import java.util.List;

public record AddressCreateDto(
        String addressName,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String postalBox,
        Long countryId,
        List<Representative> representatives,
        String forGoogleMapsSearch,

        Boolean active
) {
}
