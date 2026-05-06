package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum ActionTriggerEnum {
    IN("IN"),
    MIDDLE("MIDDLE"),
    OUT("OUT");

    private final String label;

    ActionTriggerEnum(String label) {
        this.label = label;
    }

}
