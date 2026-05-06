package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum ContractTypeEnum {
    BUY_AND_SELL("Buy and Sell"),
    BUY("Buy"),
    SELL("Sell");

    private final String label;

    ContractTypeEnum(String label) {
        this.label = label;
    }

}
