package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum AccessTypeEnum {

    READ("Read"),
    FULL("Full");

    private final String label;

    AccessTypeEnum(String label) {
        this.label = label;
    }

}
