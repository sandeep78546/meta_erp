package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.enumarated.StageTypeEnum;

import java.util.List;

public record StageCreateDto(

        Long modelId,
        String description,
        StageTypeEnum type,
        Long position,
        //List<Action> actions
        List<Contract> contracts
) {
}
