package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.Country;
import uk.co.metaenterprices.api.domain.Representative;

import java.util.List;

public record AddressDetailDto(
        Long id,
        String addressName,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String postalBox,
        Boolean active,
        List<Representative> representatives,
        String forGoogleMapsSearch,
        Country country
) {

    public AddressDetailDto(Address address) {
        this(
                address.getId(),
                address.getAddressName(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getPostalBox(),
                address.getActive(),
                address.getRepresentatives(),
                address.getForGoogleMapsSearch(),
                address.getCountry()
        );
    }
}

