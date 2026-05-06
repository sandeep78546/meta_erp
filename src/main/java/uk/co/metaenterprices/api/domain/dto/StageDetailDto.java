package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Stage;
import uk.co.metaenterprices.api.domain.enumarated.StageTypeEnum;

import java.util.List;

public record StageDetailDto(
        Long id,
        String description,
        StageTypeEnum type,
        Long position,
        // List<ContractResumedDto> contracts,
        Boolean active
) {

    public StageDetailDto(Stage stage) {
        this(
                stage.getId(),
                stage.getDescription(),
                stage.getType(),
                stage.getPosition(),
           //     stage.getContracts().stream().map(c -> new ContractResumedDto(c)).toList(),
                stage.getActive()
        );
    }
}
