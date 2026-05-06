package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public record DealSearchDto(
        Long id,
        Contact contact

) {

    public DealSearchDto(Deal deal) {
        this(deal.getId(), deal.getContact());
    }


}