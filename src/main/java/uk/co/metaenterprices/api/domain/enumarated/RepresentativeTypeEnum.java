package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum RepresentativeTypeEnum {
    SALES("SALES"),
    BUYER("BUYER");

    private final String label;

    RepresentativeTypeEnum(String label) {
        this.label = label;
    }
}
