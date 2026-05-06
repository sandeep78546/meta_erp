package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Access;

import java.util.List;

public record AccessGroupUpdateDto(

        Long id,
        String name,
        List<Access> accessList,
        Boolean active
) {
}
