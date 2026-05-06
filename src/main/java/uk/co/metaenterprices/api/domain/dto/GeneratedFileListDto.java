package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.GeneratedFile;

public record GeneratedFileListDto(
        Long id,
        String name,
        Long contractId,
        Long templateId
) {

    public GeneratedFileListDto(GeneratedFile generatedFile) {
        this(
                generatedFile.getId(),
                generatedFile.getName(),
                generatedFile.getContract().getId(),
                generatedFile.getTemplateId()
        );
    }

}
