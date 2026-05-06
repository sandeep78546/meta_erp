package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import uk.co.metaenterprices.api.domain.dto.DealDto;
import uk.co.metaenterprices.api.domain.enumarated.DealPaymentStatusEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter@Setter
public class Deal implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    private Company metaCompany;
    
    @ManyToOne
    private Representative metaRepresentative;
    
    @ManyToOne
    private Contact contact;
    
    @ManyToOne
    private Representative contactRepresentative;
    
    @ManyToOne
    private Address address;

    @ManyToOne
    private Address shippingAddress;

    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = DealProduct.class)
    private List<DealProduct> products;
    
    @ManyToOne
    private BankAccount paymentAccount;

    @ManyToOne
    private Currency currency;
    
    @ManyToOne
    private PaymentType paymentType;
    
    @ManyToOne
    private PaymentTermsType paymentTermsType;
    
    private Double dollarConvertionRate;
    
    private String paymentTerms;
    
    private String incoterms;

    private String externalOrderNumber;

    private Double advancedPayment;

    @Lob
    @Column
    private String notes;

    @Lob
    @Column
    private String creditNoteText;

    @Lob
    @Column
    private String debitNoteText;
/*
    @Enumerated(EnumType.STRING)
    DealPaymentStatusEnum paymentStatus;*/

    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    LocalDateTime paymentDate;

    @Transient
    public DealPaymentStatusEnum getPaymentStatus() {
        if (this.paymentDate != null) {
            return DealPaymentStatusEnum.PAID;
        }
        return DealPaymentStatusEnum.PENDING;
    }

    @OneToOne
    private Offer offer;

    @ManyToOne
    private Country countryOfOrigin;

    public Deal() {
        
    }
    
    public Deal(DealDto data) {
//        this.metaCompany = data.metaCompany();
        this.metaRepresentative = data.metaRepresentative();
        this.contact = data.contact();
        this.contactRepresentative = data.contactRepresentative();
        this.address = data.address();
        this.shippingAddress = data.shippingAddress();
        this.products = data.products();
        this.paymentAccount = data.paymentAccount();
        this.currency = data.currency();
        this.paymentType = data.paymentType();
        this.paymentTermsType = data.paymentTermsType();
        this.dollarConvertionRate = data.dollarConvertionRate();
        this.paymentTerms = data.paymentTerms();
        this.incoterms = data.incoterms();
        this.offer = data.offer();
        this.externalOrderNumber = data.externalOrderNumber();
        this.advancedPayment = data.advancedPayment();
        this.notes = data.notes();
        this.creditNoteText = data.creditNoteText();
        this.debitNoteText = data.debitNoteText();
    }
    
}
