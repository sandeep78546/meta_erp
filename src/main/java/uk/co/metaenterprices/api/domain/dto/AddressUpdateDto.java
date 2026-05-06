package uk.co.metaenterprices.api.domain.dto;

import jakarta.validation.constraints.NotNull;
import uk.co.metaenterprices.api.domain.Representative;

import java.util.List;

public record AddressUpdateDto(
        @NotNull
        Long id,
        String addressName,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String postalBox,
        Long countryId,
        List<Representative> representatives,
        Boolean active,
        String forGoogleMapsSearch
) {
}
