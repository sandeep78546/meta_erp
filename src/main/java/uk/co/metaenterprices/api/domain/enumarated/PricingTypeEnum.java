package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum PricingTypeEnum {
    LME("LME"),
    CUSTOM("Custom");

    private final String label;

    PricingTypeEnum(String label) {
        this.label = label;
    }

}
