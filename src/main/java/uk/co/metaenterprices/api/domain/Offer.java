package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.OfferDto;
import uk.co.metaenterprices.api.domain.enumarated.OfferStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.OfferTypeEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Table
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter@Setter
@EqualsAndHashCode(of = "id")
public class Offer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String orderCode;

    private String description;

    private String paymentTerms;

    private String salesInvoiceNumber;

    private LocalDateTime salesInvoiceDate;

    private String salesOrder;

    private String currency;

    @Enumerated(EnumType.STRING)
    private OfferTypeEnum type;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime dueDate;

    @ElementCollection
    private List<String> tags;

    private String qualityCheck;

    private String packing;

    private String suppliesNote;

    private String customerPurchaseOrder;

    private String deliveryTerms;

    private String modeOfPayment;

    @ElementCollection
    private List<Long> memberIds;

    @JoinColumn(name = "offer_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Comment.class)
    private List<Comment> comments;

    @JoinColumn(name = "offer_id")
    @OneToMany/*(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = GeneratedFile.class)*/
    private List<GeneratedFile> generatedFiles;

    @JsonManagedReference(value="offer-upload")
    @JoinColumn(name = "offer_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = UploadedFile.class)
    private List<UploadedFile> uploadedFiles;

    private Boolean active;

    private String transportNotes;

    private BigDecimal transportPriceAgreed;

    private String transportSpecialNotes;

    private LocalDateTime loadingDate;

    @Version
    Long version;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "purchase_id", referencedColumnName = "id")
    private Deal purchase;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "sale_id", referencedColumnName = "id")
    private Deal sale;

    @Enumerated(EnumType.STRING)
    private OfferStatusEnum status;

    @Lob
    @Column
    private String cancellationReason;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime cancellationDate;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    private LocalDateTime closeDate;

    private String internalNotes;

    private String deliveryPlan;

    private String quotationalPeriod;

    private String weights;

    private String paymentDescription;

    private String terms;

    private String extraInformation;

    private String subject;

    private Long contractIdWhenPromoted;

    private String contractOrderCodeWhenPromoted;

    @Transient
    public List<Long> getMetaCompaniesIds() {
       List<Long> ids = new ArrayList<>();
        if (this.getPurchase() != null) {
            ids.add(this.getPurchase().getMetaCompany().getId());
        }//if

        if (this.getSale() != null) {
            ids.add(this.getSale().getMetaCompany().getId());
        }//if

        return ids;
    }

    @Transient
    @JsonIgnore
    public Long getLanguageId() {
        try {
            if (type.equals(OfferTypeEnum.BUY)) {
                return this.getPurchase().getContact().getLanguage().getId();
            } else {
                return this.getSale().getContact().getLanguage().getId();
            }//if
        } catch (Exception e) {
            String s = String.format("Language not found for offer %s ",  this.getOrderCode());
            throw new IllegalArgumentException(s);
        }//if
    }


    public Offer(OfferDto data) {
        this.id = data.id();
        this.orderCode = data.orderCode();
        this.currency = data.currency();
        this.description = data.description();
        this.paymentTerms = data.paymentTerms();
        this.type = data.type();
        this.dueDate = LocalDateTime.ofEpochSecond(data.dueDate(), 0, ZoneOffset.UTC);
        this.tags = data.tags();
        this.qualityCheck = data.qualityCheck();
        this.packing = data.packing();
        this.suppliesNote = data.suppliesNote();
        this.customerPurchaseOrder = data.customerPurchaseOrder();
        this.deliveryTerms = data.deliveryTerms();
        this.modeOfPayment = data.modeOfPayment();
        this.memberIds = data.memberIds();
        this.comments = data.comments();
        this.setActive(true);
        this.transportNotes = data.transportNotes();
        this.transportPriceAgreed = data.transportPriceAgreed();
        this.transportSpecialNotes = data.transportSpecialNotes();
        if (loadingDate != null) {
            this.loadingDate = LocalDateTime.ofEpochSecond(data.loadingDate(), 0, ZoneOffset.UTC);
        }
        
        if (data.purchase()!= null) {
            this.purchase = data.purchase();
        }//if
        
        if (data.sale()!= null) {
            this.sale = data.sale();
        }//if
        this.status = OfferStatusEnum.OPEN;

        this.internalNotes = data.internalNotes();

        this.deliveryPlan = data.deliveryPlan();

        this.quotationalPeriod = data.quotationalPeriod();

        this.weights = data.weights();

        this.paymentDescription = data.paymentDescription();

        this.terms = data.terms();

        this.extraInformation = data.extraInformation();

        this.subject = data.subject();

    }

    public void updateInfo(OfferDto data) {

        if (data.orderCode() != null) {
            this.orderCode = data.orderCode();
        }
        if (data.description() != null) {
            this.description = data.description();
        }
        if (data.paymentTerms() != null) {
            this.paymentTerms = data.paymentTerms();
        }
        if (data.salesInvoiceDate() != null) {
            this.salesInvoiceDate = LocalDateTime.ofEpochSecond(data.salesInvoiceDate(), 0, ZoneOffset.UTC);
        }
        if (data.currency() != null) {
            this.currency = data.currency();
        }
        if (data.type() != null) {
            this.type = data.type();
        }
        if (data.dueDate() != null) {
            this.dueDate = LocalDateTime.ofEpochSecond(data.dueDate(), 0, ZoneOffset.UTC);
        }
        if (data.tags() != null) {
            this.tags = data.tags();
        }
        if (data.qualityCheck() != null) {
            this.qualityCheck = data.qualityCheck();
        }
        if (data.packing() != null) {
            this.packing = data.packing();
        }
        if (data.suppliesNote() != null) {
            this.suppliesNote = data.suppliesNote();
        }
        if (data.customerPurchaseOrder() != null) {
            this.customerPurchaseOrder = data.customerPurchaseOrder();
        }
        if (data.deliveryTerms() != null) {
            this.deliveryTerms = data.deliveryTerms();
        }
        if (data.modeOfPayment() != null) {
            this.modeOfPayment = data.modeOfPayment();
        }
        if (data.generatedFiles() != null && !data.generatedFiles().isEmpty()) {
            this.generatedFiles = data.generatedFiles();
        }
        if (data.memberIds() != null) {
            this.memberIds = data.memberIds();
        }
        if (data.comments() != null && !data.comments().isEmpty()) {
            this.comments = data.comments();
        }
        if (data.active() != null) {
            this.active = data.active();
        }
        if (data.transportNotes() != null) {
            this.transportNotes = data.transportNotes();
        }
        if (data.transportPriceAgreed() != null) {
            this.transportPriceAgreed = data.transportPriceAgreed();
        }
        if (data.transportSpecialNotes() != null) {
            this.transportSpecialNotes = data.transportSpecialNotes();
        }
        if (data.loadingDate() != null) {
            this.loadingDate = LocalDateTime.ofEpochSecond(data.loadingDate(), 0, ZoneOffset.UTC);
        }

        if (data.purchase() != null) {
            this.purchase = data.purchase();
        }//if

        if (data.sale() != null) {
            this.sale = data.sale();
        }//if

        if (data.status() != null) {
            this.status = data.status();
        }

        if (data.cancellationReason() != null) {
            this.cancellationReason = data.cancellationReason();
        }

        if (data.internalNotes() != null) {
            this.internalNotes = data.internalNotes();
        }

        if (data.deliveryPlan() != null) {
            this.deliveryPlan = data.deliveryPlan();
        }

        if (data.quotationalPeriod() != null) {
            this.quotationalPeriod = data.quotationalPeriod();
        }

        if (data.weights() != null) {
            this.weights = data.weights();
        }

        if (data.paymentDescription() != null) {
            this.paymentDescription = data.paymentDescription();
        }

        if (data.terms() != null) {
            this.terms = data.terms();
        }

        if (data.extraInformation() != null) {
            this.extraInformation = data.extraInformation();
        }

        if (data.subject() != null) {
            this.subject = data.subject();
        }

    }
}
