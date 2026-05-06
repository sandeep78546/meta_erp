package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Offer;
import uk.co.metaenterprices.api.domain.enumarated.OfferStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.OfferTypeEnum;

import java.time.ZoneOffset;
import java.util.Optional;

public record OfferListDto(
        Long id,
        String orderCode,
        OfferTypeEnum type,
        OfferStatusEnum status,
        String subject,
        Long dueDate,
        Long loadingDate,
        Long cancellationDate,
        Long closeDate,

        String contractOrderCodeWhenPromoted
) {


    public OfferListDto(Offer offer) {
        this(
                offer.getId(),
                offer.getOrderCode(),
                offer.getType(),
                offer.getStatus(),
                offer.getSubject(),
                offer.getDueDate().toEpochSecond(ZoneOffset.UTC),
                (Optional.ofNullable(offer.getLoadingDate()).isPresent()) ? (offer.getLoadingDate().toEpochSecond(ZoneOffset.UTC)) : null,
                (Optional.ofNullable(offer.getCancellationDate()).isPresent()) ? (offer.getCancellationDate().toEpochSecond(ZoneOffset.UTC)) : null,
                (Optional.ofNullable(offer.getCloseDate()).isPresent()) ? (offer.getCloseDate().toEpochSecond(ZoneOffset.UTC)) : null,
                offer.getContractOrderCodeWhenPromoted()

        );
    }

}
