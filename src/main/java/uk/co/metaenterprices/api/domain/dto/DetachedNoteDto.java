package uk.co.metaenterprices.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DetachedNoteDto(Long id, Long contractId, Long generatedFileId, String noteKind, String complement, List<DetachedNoteDetailDto> details)
{}
