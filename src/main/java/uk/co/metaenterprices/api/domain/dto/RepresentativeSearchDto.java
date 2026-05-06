package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Representative;

public record RepresentativeSearchDto(
        Long id,
        String name
) {
    public RepresentativeSearchDto(Representative representative) {
            this(
                representative.getId(),
                representative.getName()
            );
        }

}
