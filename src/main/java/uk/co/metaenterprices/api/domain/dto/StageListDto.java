package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Stage;
import uk.co.metaenterprices.api.domain.enumarated.StageTypeEnum;

import java.util.List;

public record StageListDto(
        Long id,
        String description,
        StageTypeEnum type,
        Long position,
        List<Contract> contracts,
        Boolean active,
        Long version
) {
    public StageListDto(Stage stage) {
        this(
                stage.getId(),
                stage.getDescription(),
                stage.getType(),
                stage.getPosition(),
                stage.getContracts(),
                stage.getActive(),
                stage.getVersion()
        );
    }
}
