package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Access;

import java.util.List;

public record AccessGroupCreateDto(

        String name,
        List<Access> accessList
) {
}
