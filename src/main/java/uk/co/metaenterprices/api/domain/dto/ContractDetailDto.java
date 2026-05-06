package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public record ContractDetailDto(
        Long id,
        Long stageContractId,
        String orderCode,
        String description,
        String paymentTerms,
        Optional<String> salesInvoiceNumber,
        Long salesInvoiceDate,
        Optional<String> salesOrder,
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
        Long version,
        String transportNotes,
        BigDecimal transportPriceAgreed,
        String transportSpecialNotes,
        Long loadingDate,
        DealDto purchase,
        DealDto sale,
        ContractStatusEnum status,
        String cancellationReason,
        AssociationStatusEnum associationStatus,
        String modeOfTransport,
        String portOfLoading,
        String portOfDelivery,
        Double weightTolerance,
        Long cancellationDate,
        Long closeDate,
        String proformaInvoiceNumberFormatted,
        String commercialInvoiceNumberFormatted
) {
    
    
    public ContractDetailDto(Contract contract) {


        this(
                contract.getId(),
                contract.getStageContractId(),
                contract.getOrderCode(),
                contract.getDescription(),
                contract.getPaymentTerms(),
                Optional.ofNullable(contract.getSalesInvoiceNumber()),
                (Optional.ofNullable(contract.getSalesInvoiceDate()).isPresent()) ? (contract.getSalesInvoiceDate().toEpochSecond(ZoneOffset.UTC)) : null,
                Optional.ofNullable(contract.getSalesOrder()),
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
                contract.getVersion(),
                contract.getTransportNotes(),
                contract.getTransportPriceAgreed(),
                contract.getTransportSpecialNotes(),
                (Optional.ofNullable(contract.getLoadingDate()).isPresent()) ? (contract.getLoadingDate().toEpochSecond(ZoneOffset.UTC)) : null,
                (contract.getPurchase() != null ? new DealDto(contract.getPurchase()) : null),
                (contract.getSale() != null ? new DealDto(contract.getSale()) : null),
                contract.getStatus(),
                contract.getCancellationReason(),
                contract.getAssociationStatus(),
                contract.getModeOfTransport(),
                contract.getPortOfLoading(),
                contract.getPortOfDelivery(),
                contract.getWeightTolerance(),
                (contract.getCancellationDate() != null ? contract.getCancellationDate().toEpochSecond(ZoneOffset.UTC) : null),
                (contract.getCloseDate() != null ? contract.getCloseDate().toEpochSecond(ZoneOffset.UTC) : null),
                contract.getProformaInvoiceNumberFormatted(),
                contract.getCommercialInvoiceNumberFormatted()

        );
    }

}
