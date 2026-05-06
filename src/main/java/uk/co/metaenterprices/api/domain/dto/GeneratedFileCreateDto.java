package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;

public record GeneratedFileCreateDto(

        String name,
        Contract contract,
        Long templateId,
        String content
) {
}
