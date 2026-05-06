package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;

public record ContractSearchDto(
        Long id,
        String description,
        String orderCode,
        DealSearchDto purchase,
        DealSearchDto sale

) {
    public ContractSearchDto(Contract contract) {
        this(
                contract.getId(),
                contract.getDescription(),
                contract.getOrderCode(),
                (contract.getPurchase() != null ? new DealSearchDto(contract.getPurchase()) : null),
                (contract.getSale() != null ? new DealSearchDto(contract.getSale()) : null)
        );
    }
}

