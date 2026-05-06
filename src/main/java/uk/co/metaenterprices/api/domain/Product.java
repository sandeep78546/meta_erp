package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.ProductCreateDto;
import uk.co.metaenterprices.api.domain.dto.ProductUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ProductCategoryEnum;

import java.io.Serializable;

@Table(name = "products")
@Entity(name = "Product")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Product implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    private String symbol;
    private String code;
    private String baseCodeAnnexIX;
    private String itemSpecification;
    private String UOM;
    private String euListOfWastes;
    @Enumerated(EnumType.STRING)
    private ProductCategoryEnum productCategory;

    /*@JsonBackReference
    @JoinColumn(name = "contact_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Contact contact;*/
    
    private Boolean active;

//    @JsonIgnore
//    @JsonManagedReference(value = "productcontracts_product")
//    @JoinColumn(name = "product_id")
//    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = ProductContract.class)
//    private List<ProductContract> productContracts;
    
//    @Version
//    @JsonIgnore
//    private Long version;

    private String hsCode;

    public Product(ProductCreateDto data) {
        this.name = data.name();
        this.symbol = data.symbol();
        this.code = data.code();
        this.baseCodeAnnexIX = data.baseCodeAnnexIX();
        this.itemSpecification = data.itemSpecification();
        this.UOM = data.UOM();
        this.euListOfWastes = data.euListOfWastes();
        this.active = true;
        this.hsCode = data.hsCode();
        this.productCategory = data.productCategory();
    }

    public void updateInfo(ProductUpdateDto data) {

        if (data.name() != null) {
            this.name = data.name();
        }
        if (data.symbol() != null) {
            this.symbol = data.symbol();
        }
        if (data.code() != null) {
            this.code = data.code();
        }
        if (data.baseCodeAnnexIX() != null) {
            this.baseCodeAnnexIX = data.baseCodeAnnexIX();
        }
        if (data.itemSpecification() != null) {
            this.itemSpecification = data.itemSpecification();
        }
        if (data.UOM() != null) {
            this.UOM = data.UOM();
        }
        if (data.euListOfWastes() != null) {
            this.euListOfWastes = data.euListOfWastes();
        }
        if (this.active != data.active()) {
            this.active = data.active();
        }
        if (data.hsCode() != null) {
            this.hsCode = data.hsCode();
        }
        if (data.productCategory()!= null) {
            this.productCategory = data.productCategory();
        }
    }
}
