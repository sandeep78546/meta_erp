package uk.co.metaenterprices.api.application.events;

public class OrderCodeChangedEvent {
    private final Long contractId;
    private final String oldOrderCode;
    private final String newOrderCode;

    public OrderCodeChangedEvent(Long contractId, String oldOrderCode, String newOrderCode) {
        this.contractId = contractId;
        this.oldOrderCode = oldOrderCode;
        this.newOrderCode = newOrderCode;
    }

    public Long getContractId() {
        return contractId;
    }

    public String getOldOrderCode() {
        return oldOrderCode;
    }

    public String getNewOrderCode() {
        return newOrderCode;
    }
}