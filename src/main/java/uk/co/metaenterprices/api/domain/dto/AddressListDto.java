package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Address;

public record AddressListDto(
        Long id,
        String addressName,
        String addressLine1,
        String addressLine2,
        String city,
        String state,
        String postalCode,
        String postalBox,
        Boolean active
) {

    public AddressListDto(Address address) {
        this(
                address.getId(),
                address.getAddressName(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getPostalBox(),
                address.getActive()
        );
    }
}
