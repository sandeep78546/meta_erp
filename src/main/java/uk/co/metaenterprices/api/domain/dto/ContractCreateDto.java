package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.math.BigDecimal;
import java.util.List;

public record ContractCreateDto(

        Long stageContractId,
        String orderCode,
        String description,
        String paymentTerms,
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
        List<ProductContract> productContracts,
        BankAccount salesCompanyBankAccount,
        String transportNotes,
        BigDecimal transportPriceAgreed,
        String transportSpecialNotes,
        Long loadingDate,
        Deal purchase,
        Deal sale,
        Offer offer,
        String modeOfTransport,
        String portOfLoading,
        String portOfDelivery,
        Double weightTolerance
) {
}
