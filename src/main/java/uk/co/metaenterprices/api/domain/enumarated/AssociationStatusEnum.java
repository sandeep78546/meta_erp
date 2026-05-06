package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum AssociationStatusEnum {

    NOT_APPLY("NOT_APPLY"),
    PENDING("PENDING"),
    PARTIAL("PARTIAL"),
    COMPLETE("COMPLETE");

    private final String label;

    AssociationStatusEnum(String label) {
        this.label = label;
    }

}
