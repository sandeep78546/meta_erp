package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum DetachedNoteKindEnum {

    CREDIT("CREDIT"),
    DEBIT("DEBIT");

    private final String label;

    DetachedNoteKindEnum(String label) {
        this.label = label;
    }

}
