package uk.co.metaenterprices.api.domain;

import lombok.*;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = {"containerNumber", "dealProduct"})
public class Container {

    private String containerNumber;
    private DealProduct dealProduct;
    private Double grossWeight;
    private Double netWeight;
    private Double quantityReceived;

    public void addValues(Double grossWeight, Double netWeight, Double quantityReceived) {
        this.grossWeight = (this.grossWeight == null ? 0.0 : this.grossWeight) +
                (grossWeight == null ? 0.0 : grossWeight);
        this.netWeight = (this.netWeight == null ? 0.0 : this.netWeight) +
                (netWeight == null ? 0.0 : netWeight);
        this.quantityReceived = (this.quantityReceived == null ? 0.0 : this.quantityReceived) +
                (quantityReceived == null ? 0.0 : quantityReceived);
    }
}