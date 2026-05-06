package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.GeneratedFile;

public record GeneratedFileDetailDto(
        Long id,
        String name,
        Long contractId,
        Long templateId,
        String content
) {

    public GeneratedFileDetailDto(GeneratedFile generatedFile) {
        this(
                generatedFile.getId(),
                generatedFile.getName(),
                generatedFile.getContract().getId(),
                generatedFile.getTemplateId(),
                generatedFile.getContent()
        );
    }

}
