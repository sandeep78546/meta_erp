package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Access;
import uk.co.metaenterprices.api.domain.AccessGroup;

import java.util.List;

public record AccessGroupListDto(

        Long id,
        String name,
        List<Access> accessList,
        Boolean active
) {

    public AccessGroupListDto(AccessGroup accessGroup) {
        this(accessGroup.getId(), accessGroup.getName(), accessGroup.getAccessList(), accessGroup.getActive());
    }
}
