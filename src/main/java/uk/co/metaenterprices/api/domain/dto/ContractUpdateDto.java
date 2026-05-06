package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public record ContractUpdateDto(
        Long id,
        String orderCode,
        String description,
        String paymentTerms,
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
        List<GeneratedFile> generatedFiles,
        List<Long> memberIds,
        List<Comment> comments,
        List<Checklist> checklists,
        List<PackingList> packingLists,
        Boolean active,
        String transportNotes,
        BigDecimal transportPriceAgreed,
        String transportSpecialNotes,
        Long loadingDate,
        Deal purchase,
        Deal sale,
        ContractStatusEnum status,
        String cancellationReason,
        String modeOfTransport,
        String portOfLoading,
        String portOfDelivery,
        Double weightTolerance
) {
    public ContractUpdateDto(Contract contract) {

        this(
                contract.getId(),
                contract.getOrderCode(),
                contract.getDescription(),
                contract.getPaymentTerms(),
                (Optional.ofNullable(contract.getSalesInvoiceDate()).isPresent()) ? (contract.getSalesInvoiceDate().toEpochSecond(ZoneOffset.UTC)) : null,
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
                contract.getGeneratedFiles(),
                contract.getMemberIds(),
                contract.getComments(),
                contract.getChecklists(),
                contract.getPackingLists(),
                contract.getActive(),
                contract.getTransportNotes(),
                contract.getTransportPriceAgreed(),
                contract.getTransportSpecialNotes(),
                (Optional.ofNullable(contract.getLoadingDate()).isPresent()) ? (contract.getLoadingDate().toEpochSecond(ZoneOffset.UTC)) : null,
                contract.getPurchase(),
                contract.getSale(),
                contract.getStatus(),
                contract.getCancellationReason(),
                contract.getModeOfTransport(),
                contract.getPortOfLoading(),
                contract.getPortOfDelivery(),
                contract.getWeightTolerance()
        );
    }


}
