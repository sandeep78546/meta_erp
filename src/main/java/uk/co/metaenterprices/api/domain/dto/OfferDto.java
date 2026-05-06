package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Comment;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.GeneratedFile;
import uk.co.metaenterprices.api.domain.Offer;
import uk.co.metaenterprices.api.domain.enumarated.OfferStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.OfferTypeEnum;

import java.math.BigDecimal;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public record OfferDto(
        Long id,
        String orderCode,
        String description,
        String paymentTerms,
        Optional<String> salesInvoiceNumber,
        Long salesInvoiceDate,
        Optional<String> salesOrder,
        String currency,
        OfferTypeEnum type,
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
        Boolean active,
        Long version,
        String transportNotes,
        BigDecimal transportPriceAgreed,
        String transportSpecialNotes,
        Long loadingDate,
        Deal purchase,
        Deal sale,
        OfferStatusEnum status,
        String cancellationReason,
        String internalNotes,
        String deliveryPlan,
        String quotationalPeriod,
        String weights,
        String paymentDescription,
        String terms,
        String extraInformation,
        String subject,
        Long contractIdWhenPromoted,
        String contractOrderCodeWhenPromoted

) {


    public OfferDto(Offer offer) {
        this(
                offer.getId(),
                offer.getOrderCode(),
                offer.getDescription(),
                offer.getPaymentTerms(),
                Optional.ofNullable(offer.getSalesInvoiceNumber()),
                (Optional.ofNullable(offer.getSalesInvoiceDate()).isPresent()) ? (offer.getSalesInvoiceDate().toEpochSecond(ZoneOffset.UTC)) : null,
                Optional.ofNullable(offer.getSalesOrder()),
                offer.getCurrency(),
                offer.getType(),
                offer.getDueDate().toEpochSecond(ZoneOffset.UTC),
                offer.getTags(),
                offer.getQualityCheck(),
                offer.getPacking(),
                offer.getSuppliesNote(),
                offer.getCustomerPurchaseOrder(),
                offer.getDeliveryTerms(),
                offer.getModeOfPayment(),
                offer.getGeneratedFiles(),
                offer.getMemberIds(),
                offer.getComments(),
                offer.getActive(),
                offer.getVersion(),
                offer.getTransportNotes(),
                offer.getTransportPriceAgreed(),
                offer.getTransportSpecialNotes(),
                (Optional.ofNullable(offer.getLoadingDate()).isPresent()) ? (offer.getLoadingDate().toEpochSecond(ZoneOffset.UTC)) : null,
                offer.getPurchase(),
                offer.getSale(),
                offer.getStatus(),
                offer.getCancellationReason(),
                offer.getInternalNotes(),
                offer.getDeliveryPlan(),
                offer.getQuotationalPeriod(),
                offer.getWeights(),
                offer.getPaymentDescription(),
                offer.getTerms(),
                offer.getExtraInformation(),
                offer.getSubject(),
                offer.getContractIdWhenPromoted(),
                offer.getContractOrderCodeWhenPromoted()

        );
    }

}
