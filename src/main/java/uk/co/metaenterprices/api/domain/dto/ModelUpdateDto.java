package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Stage;

import java.util.List;

public record ModelUpdateDto(
        Long id,
        String description,
        List<Stage> stages,
        Boolean active
) {
}
