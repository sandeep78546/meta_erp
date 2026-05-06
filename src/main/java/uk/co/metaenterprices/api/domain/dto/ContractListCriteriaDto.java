package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.util.Date;

public record ContractListCriteriaDto(
        ContractStatusEnum status,
        Date startDate,
        Date endDate,
        ContractTypeEnum type,
        Long purchase,
        Long sale)
{}
