package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum ProductContractStatusEnum {
    IN_PROGRESS("IN PROGRESS"),
    STORED("STORED");

    private final String label;

    ProductContractStatusEnum(String label) {
        this.label = label;
    }

}
