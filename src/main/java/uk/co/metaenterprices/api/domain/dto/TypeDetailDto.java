package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Type;

public record TypeDetailDto(Long id, String name, Boolean active) {
    public TypeDetailDto(Type type) {
        this(type.getId(), type.getName(), type.getActive());
    }
}
