package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.enumarated.StageTypeEnum;

import java.util.List;

public record StageUpdateDto(
        Long modelId,
        String description,
        StageTypeEnum type,
        Long position,
        List<Contract> contracts
) {
}
