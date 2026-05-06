package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Table(name = "sellercontracts")
@Entity(name = "SellerContract")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class SellerContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long contactId;
    private Long contactPersonId;
    private Long shippingAddressId;
    @JsonManagedReference(value = "sellercontract_productcontract")
    @JoinColumn(name = "sellercontract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = ProductContract.class)
    private List<ProductContract> productContracts;
    @JsonBackReference(value = "contract_sellercontract")
    //@JoinColumn(name = "contract_id")
    @OneToOne()
    private Contract contract;
    @Version
    private Long version;

}
