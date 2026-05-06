package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Type;

public record TypeListDto(Long id, String name, Boolean active) {
    public TypeListDto(Type type) {
        this(type.getId(), type.getName(), type.getActive());
    }
}
