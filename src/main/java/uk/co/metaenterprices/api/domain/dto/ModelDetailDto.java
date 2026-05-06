package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Model;
import uk.co.metaenterprices.api.domain.Stage;

import java.util.List;

public record ModelDetailDto(
        Long id,
        String description,
        List<Stage> stages,
        Long version,
        Boolean active
) {
    public ModelDetailDto(Model model) {
        this(model.getId(), model.getDescription(), model.getStages(), model.getVersion(), model.getActive());
    }
}
