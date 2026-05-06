package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.PackType;

public record PackTypeDto(
        Long id,
        String description,
        Boolean active
) {
    public PackTypeDto(PackType packType) {
        this(packType.getId(), packType.getDescription(), packType.getActive());
    }
}
