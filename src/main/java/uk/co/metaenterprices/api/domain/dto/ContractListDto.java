package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.time.ZoneOffset;
import java.util.List;

public record ContractListDto(
        Long id,
        Long stageContractId,
        String orderCode,
        String description,
        String paymentTerms,
        String salesInvoiceNumber,
        Long salesInvoiceDate,
        String salesOrder,
        String currency,
        ContractTypeEnum type,
        Long dueDate,
        List<String> tags,
        String qualityCheck,
        String packing,
        String suppliesNote,
        String customerPurchaseOrder,
        String deliveryTerms,
        String modeOfPayment,
        List<Long> memberIds,
        List<Comment> comments,
        List<Checklist> checklists,
        List<PackingList> packingLists,
        Boolean active,
        Long version,
        Deal purchase,
        Deal sale
) {
    public ContractListDto(Contract contract) {
        this(
                contract.getId(),
                contract.getStageContractId(),
                contract.getOrderCode(),
                contract.getDescription(),
                contract.getPaymentTerms(),
                contract.getSalesInvoiceNumber(),
                contract.getSalesInvoiceDate() == null ? 0: contract.getSalesInvoiceDate().toEpochSecond(ZoneOffset.UTC),
                contract.getSalesOrder(),
                contract.getCurrency(),
                contract.getType(),
                contract.getDueDate().toEpochSecond(ZoneOffset.UTC),
                contract.getTags(),
                contract.getQualityCheck(),
                contract.getPacking(),
                contract.getSuppliesNote(),
                contract.getCustomerPurchaseOrder(),
                contract.getDeliveryTerms(),
                contract.getModeOfPayment(),
                contract.getMemberIds(),
                contract.getComments(),
                contract.getChecklists(),
                contract.getPackingLists(),
                contract.getActive(),
                contract.getVersion(),
                contract.getPurchase(),
                contract.getSale()
        );
    }
}
