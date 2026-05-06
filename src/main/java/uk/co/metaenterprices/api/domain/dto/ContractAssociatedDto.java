package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Company;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.DealProduct;

import java.util.List;

public record ContractAssociatedDto(
        Long id,
        String orderCode,
        String purchaseName,
        Company metaCompany,
        List<DealProduct> products
) {
    public ContractAssociatedDto(Contract contract) {
        this(
                contract.getId(),
                contract.getOrderCode(),
                contract.getPurchase().getContact().getName(),
                contract.getPurchase().getMetaCompany(),
                contract.getPurchase().getProducts()
        );
    }
}
