package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "packs")
@Entity(name = "Pack")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Pack {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String containerNumber;
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    @JoinColumn(name = "product_id")
    @ManyToOne(fetch = FetchType.EAGER, cascade = {})
    private Product product;

    @ManyToOne
    private DealProduct dealProduct;

    private String packingType;
    private Integer qtyPacking;
    private Double grossWeight;
    private Double netWeight;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "packinglist_id", nullable = false)

    private PackingList packinglist;
    private Boolean active;
    @Version
    private Long version;

    private Double quantityReceived;
    
}
