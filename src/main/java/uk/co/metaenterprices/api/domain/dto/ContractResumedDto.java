package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.time.ZoneOffset;

public record ContractResumedDto(
        Long id,
        Long stageContractId,
        String orderCode,
        ContractTypeEnum type,
        Long dueDate,
        Boolean active
) {
    public ContractResumedDto(Contract contract) {
        this(
                contract.getId(),
                contract.getStageContractId(),
                contract.getOrderCode(),
                contract.getType(),
                contract.getDueDate().toEpochSecond(ZoneOffset.UTC),
                contract.getActive()
        );
    }

}
