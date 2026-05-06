package uk.co.metaenterprices.api.domain.dto;

public record DocumentRegenerateDto(
        Long generatedFileId,
        Long contractId
) {}
