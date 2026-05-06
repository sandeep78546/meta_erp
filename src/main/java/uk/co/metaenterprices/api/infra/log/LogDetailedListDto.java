package uk.co.metaenterprices.api.infra.log;

import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

public record LogDetailedListDto(
        Long id,
        ModuleEnum module,
        Long dataId,
        LogActionEnum action,
        String history,
        Long dateTime,
        Long userId,
        String userDisplayName,
        String userPhotoUrl
        ) {

}
