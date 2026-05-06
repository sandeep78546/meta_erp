package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum ProductCategoryEnum {
    COMMODITIES("COM"),
    RESIDUES("RES");

    private String label;

    ProductCategoryEnum(String label) {
        this.label = label;
    }
}
