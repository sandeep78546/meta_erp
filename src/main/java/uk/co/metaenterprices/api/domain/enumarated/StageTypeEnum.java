package uk.co.metaenterprices.api.domain.enumarated;

import lombok.Getter;

@Getter
public enum StageTypeEnum {

    CREATING("CREATING"),
    SHIPPING_PREPARING("SHIPPING PREPARING"),
    IN_TRANSIT("IN TRANSIT"),
    DELIVERY("DELIVERY"),
    ACCEPTED("ACCEPTED"),
    PURCHASE_ORDER("PURCHASE ORDER"),
    SALES_ORDER("SALES ORDER"),
    TRANSPORT_ORDER("TRANSPORT ORDER"),
    SHIPPING_ORDER("SHIPPING_ORDER"),
    DRAFT("DRAFT"),
    ORDER_COMPLETION("ORDER COMPLETION");

    private final String label;

    StageTypeEnum(String label) {
        this.label = label;
    }

}
