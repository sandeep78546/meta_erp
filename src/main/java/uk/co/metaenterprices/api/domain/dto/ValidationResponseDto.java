package uk.co.metaenterprices.api.domain.dto;

public record ValidationResponseDto(
        Boolean passed,
        String message,
        boolean abortProcess
) {}
