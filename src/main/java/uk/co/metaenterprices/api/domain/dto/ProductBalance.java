package uk.co.metaenterprices.api.domain.dto;

import java.math.BigDecimal;

public record ProductBalance(
    Long productId,
    String productName,
    BigDecimal balance,
    String UOM
){}
