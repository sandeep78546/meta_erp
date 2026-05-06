package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Model;

import java.util.List;

public record ModelListDto(
        Long id,
        String description,
        List<StageDetailDto> stages,
        Boolean active
) {
    public ModelListDto(Model model) {
        this(model.getId(), model.getDescription(), model.getStages().stream().map(s -> new StageDetailDto(s)).toList(), model.getActive());
    }
}
