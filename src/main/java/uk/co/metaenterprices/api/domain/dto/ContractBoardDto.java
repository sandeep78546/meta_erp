package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Checklist;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public record ContractBoardDto(
        Long id,
        String description,
        String orderCode,
        DealBoardDto purchase,
        DealBoardDto sale,
        Long stageContractId,
        ContractTypeEnum type,
        Long dueDate,
        Integer sizeOfComments

) {

    public ContractBoardDto(Long id,
                            String description,
                            String orderCode,
                            Deal purchase,
                            Deal sale,
                            Long stageContractId,
                            ContractTypeEnum type,
                            LocalDateTime dueDate,
                            Integer sizeOfComments) {
        this(   id,
                description,
                orderCode,
                (purchase != null ? new DealBoardDto(purchase) : null),
                (sale != null ? new DealBoardDto(sale) : null),
                stageContractId,
                type,
                dueDate.toEpochSecond(ZoneOffset.UTC),
                sizeOfComments
        );
    }
}

