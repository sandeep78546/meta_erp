package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum OfferTypeEnum {
    BUY("Buy"),
    SELL("Sell");

    private final String label;

    OfferTypeEnum(String label) {
        this.label = label;
    }

}
