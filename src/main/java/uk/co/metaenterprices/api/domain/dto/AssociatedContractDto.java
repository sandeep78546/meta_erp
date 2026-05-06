package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contract;

public record AssociatedContractDto(
        Long id,
        String orderCode
) {
    public AssociatedContractDto(Contract contract) {
        this(
            contract.getId(),
            contract.getOrderCode()
        );
    }
}
