package uk.co.metaenterprices.api.domain.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.math.BigDecimal;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DetachedNoteDetailDto(Long id, Long creditDebitTypeId, Long dealProductId, Long detachedNoteId, BigDecimal amount, String container, String complement)
{}
