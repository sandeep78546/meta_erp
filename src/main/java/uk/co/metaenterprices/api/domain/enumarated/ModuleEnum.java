package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum ModuleEnum {

    USERS("Users"),
    COMPANY("Company"),
    CONTACT("Contact"),
    PRODUCT("Product"),
    CONTRACT("Contract"),
    DASHBOARD("Dashboard"),
    ACCESS_CONTROL("Access control"),
    CONTRACT_CHANGE_STATE("Contract change state"),
    LOG("Log"),
    SYSTEM_SETTINGS("System settings"),
    COUNTRY("Country"),
    OFFER("Offer"),
    GENERATED_FILE("Generated file"),
    TEMPLATE("Template"),
    DETACHED_NOTES("Detached notes"),
    MOVE_BACKWARD("Move backward"),
    REACTIVATE_CONTRACT("Reactivate contract");


    private final String label;

    ModuleEnum(String label) {
        this.label = label;
    }

}
