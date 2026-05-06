package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.ProductContractCreateDto;
import uk.co.metaenterprices.api.domain.enumarated.PricingTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ProductContractStatusEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Table(name = "productcontracts")
@Entity(name = "ProductContract")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class ProductContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonBackReference(value = "productcontracts_product")
    @JoinColumn(name = "product_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Product product;
    @Enumerated(EnumType.STRING)
    private ProductContractStatusEnum status;
    private String description;
    private Double quantity;
    private String uom;
    private Double netWeight;
    private Double grossWeight;
    private String priceDescription;
    private String addDescription;
    private BigDecimal totalPrice;
    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime startDate;
    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime endDate;
    private BigDecimal lmePrice;
    private Float lmePricePercentage;
    private String euListOfWastes;
    private String itemSpecification;
    private String itemDescription;
    @JsonBackReference(value = "buyercontract_productcontract")
    @JoinColumn(name = "buyercontract_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private BuyerContract buyerContract;
    @JsonBackReference(value = "sellercontract_productcontract")
    @JoinColumn(name = "sellercontract_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private SellerContract sellerContract;
    private Double quantityCollected;
    private Double quantityShipped;
    private Double quantityReceived;
    private Long contract;
    @Enumerated(EnumType.STRING)
    private PricingTypeEnum pricingType;
    private Double rate;
    private Double premium;
    private Boolean active;
    @Version
    private Long version;
    
    @Transient
    @JsonIgnore
    private Double price;

    private String quality;

    private String packing;
    
    public ProductContract(ProductContractCreateDto data) {
        this.product = data.product();
        this.status = data.status();
        this.description = data.description();
        this.quantity = data.quantity();
        this.uom = data.uom();
        this.netWeight = data.netWeight();
        this.grossWeight = data.grossWeight();
        this.priceDescription = data.priceDescription();
        this.totalPrice = data.totalPrice();
        this.startDate = data.startDate();
        this.endDate = data.endDate();
        this.lmePrice = data.lmePrice();
        this.lmePricePercentage = data.lmePricePercentage();
        this.euListOfWastes = data.euListOfWastes();
        this.itemSpecification = data.itemSpecification();
        this.itemDescription = data.itemDescription();
        this.contract = data.contract();
        this.buyerContract = data.buyerContract();
        this.sellerContract = data.sellerContract();
        this.quantityCollected = data.quantityCollected();
        this.quantityShipped = data.quantityShipped();
        this.quantityReceived = data.quantityReceived();
        this.pricingType = data.pricingType();
        this.rate = data.rate();
        this.premium = data.premium();
        this.addDescription = data.addDescription();
        this.quality = data.quality();
        this.packing = data.packing();
    }

    public Double getPrice() {
        rate = rate == null ? 0 : rate;
        premium = premium == null ? 0 : premium;
        return rate + premium;
    }
}
