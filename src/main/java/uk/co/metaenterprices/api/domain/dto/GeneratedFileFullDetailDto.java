package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.GeneratedFile;

public record GeneratedFileFullDetailDto(
        Long id,
        String name,
        Long contractId,
        Long templateId,
        String content,
        Long offerId
) {

    public GeneratedFileFullDetailDto(GeneratedFile generatedFile) {
        this(
                generatedFile.getId(),
                generatedFile.getName(),
                generatedFile.getContract() == null ? null : generatedFile.getContract().getId(),
                generatedFile.getTemplateId(),
                generatedFile.getContent(),
                generatedFile.getOffer() == null ? null : generatedFile.getOffer().getId()
        );
    }

}
