package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum DealPaymentStatusEnum {
    PAID("PAID"),
    PENDING("PENDING"),;

    private final String label;

    DealPaymentStatusEnum(String label) {
        this.label = label;
    }
}
