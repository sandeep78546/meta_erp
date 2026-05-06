package uk.co.metaenterprices.api.infra.log;

import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

import java.time.LocalDateTime;

public record LogListDto(
        Long id,
        ModuleEnum module,
        Long dataId,
        LogActionEnum action,
        String history,
        LocalDateTime dateTime,
        Long userId
) {

    public LogListDto(Log log) {
        this(
                log.getId(),
                log.getModule(),
                log.getDataId(),
                log.getAction(),
                log.getHistory(),
                log.getDateTime(),
                log.getUserId()
        );
    }
}
