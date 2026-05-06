package uk.co.metaenterprices.api.infra.log;

import lombok.Getter;

@Getter
public enum LogActionEnum {

    CREATED("Created"),
    UPDATED("Updated"),
    DELETED("Deleted"),
    CLOSED("Closed"),
    CANCELLED("Cancelled"),
    CHANGE_STAGE("Change Stage");

    String label;

    LogActionEnum(String label) {
        this.label = label;
    }

}
