package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.metaenterprices.api.domain.dto.ContractCreateDto;
import uk.co.metaenterprices.api.domain.dto.ContractUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Table(name = "contracts")
@Entity(name = "Contract")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Contract implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    private Long stageContractId;

    @Column(nullable = false)
    private String orderCode;
    
    private String description;
    
    private String paymentTerms;
    
    private String salesInvoiceNumber;
    
    private LocalDateTime salesInvoiceDate;
    
    private String salesOrder;
    
    private String currency;
    
    @Enumerated(EnumType.STRING)
    private ContractTypeEnum type;
    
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
    
    @JsonManagedReference
    @JoinColumn(name = "contract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Comment.class)
    private List<Comment> comments;
    
    @JsonManagedReference(value = "contract_checklist")
    @JoinColumn(name = "contract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Checklist.class)
    private List<Checklist> checklists;
    
    @JsonManagedReference(value = "contract_checklist")
    @JoinColumn(name = "contract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = PackingList.class)
    private List<PackingList> packingLists;
    
    @JsonManagedReference
    @JoinColumn(name = "contract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = GeneratedFile.class)
    private List<GeneratedFile> generatedFiles;
    
    @JsonManagedReference
    @JoinColumn(name = "contract_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = UploadedFile.class)
    private List<UploadedFile> uploadedFiles;
    
    private Boolean active;
    
    private String transportNotes;
    
    private BigDecimal transportPriceAgreed;
    
    private String transportSpecialNotes;
    
    private LocalDateTime loadingDate;

    private String proformaInvoiceNumberFormatted;

    private String commercialInvoiceNumberFormatted;

    @Version
    Long version;
    
    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "purchase_id", referencedColumnName = "id")
    private Deal purchase;
    
    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "sale_id", referencedColumnName = "id")
    private Deal sale;

    @Enumerated(EnumType.STRING)
    private ContractStatusEnum status;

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

    private String modeOfTransport;
    private String portOfLoading;
    private String portOfDelivery;

    private Double weightTolerance;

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
    public AssociationStatusEnum getAssociationStatus() {
        if (!this.getType().equals(ContractTypeEnum.SELL)) {
            return AssociationStatusEnum.NOT_APPLY;
        }//if

        if (this.getSale() == null || this.getSale().getProducts() == null) {
            return AssociationStatusEnum.PENDING;
        }//if

        int totalProducts = this.getSale().getProducts().size();
        long totalAssociatedProducts = this.getSale().getProducts().stream()
                .filter(dp -> dp.getAssociatedContractId() != null).count();

        if (totalProducts == totalAssociatedProducts) {
            return AssociationStatusEnum.COMPLETE;
        } else {
            if (totalAssociatedProducts == 0) {
                return AssociationStatusEnum.PENDING;
            } else {
                return AssociationStatusEnum.PARTIAL;
            }//if
        }//if
    }

    public Contract(ContractCreateDto data) {
        this.stageContractId = data.stageContractId();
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
        this.checklists = data.checklists();
        this.packingLists = data.packingLists();
        this.setActive(true);
        this.transportNotes = data.transportNotes();
        this.transportPriceAgreed = data.transportPriceAgreed();
        this.transportSpecialNotes = data.transportSpecialNotes();
        this.modeOfTransport = data.modeOfTransport();
        this.portOfLoading = data.portOfLoading();
        this.portOfDelivery = data.portOfDelivery();
        if (loadingDate != null) {
            this.loadingDate = LocalDateTime.ofEpochSecond(data.loadingDate(), 0, ZoneOffset.UTC);
        }
        
        if (data.purchase()!= null) {
            this.purchase = data.purchase();
        }//if
        
        if (data.sale()!= null) {
            this.sale = data.sale();
        }//if
        this.status = ContractStatusEnum.OPEN;
        this.weightTolerance = data.weightTolerance();
    }

    public void updateInfo(ContractUpdateDto data) {

        if (data.orderCode() != null) {
            this.orderCode = data.orderCode().trim();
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
        if (data.salesOrder() != null) {
            this.salesOrder = data.salesOrder();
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
        if (data.checklists() != null && !data.checklists().isEmpty()) {
            this.checklists = data.checklists();
        }
        if (data.packingLists() != null && !data.packingLists().isEmpty()) {
            List<PackingList> incoming = data.packingLists();

            // Update existing packing lists (preserve their versions)
            for (PackingList existing : this.packingLists) {
                incoming.stream()
                        .filter(pl -> pl.getId() != null && pl.getId().equals(existing.getId()))
                        .findFirst()
                        .ifPresent(incomingPL -> {
                            existing.setDeliveryNote(incomingPL.getDeliveryNote());
                            existing.setStatus(incomingPL.getStatus());
                            existing.setDate(incomingPL.getDate());
                            existing.setBillOfLandingNumber(incomingPL.getBillOfLandingNumber());
                            existing.setActive(incomingPL.getActive());

                            // ✅ Handle packs properly - don't replace, update/add
                            if (incomingPL.getPacks() != null) {
                                existing.getPacks().clear();  // Remove old packs
                                incomingPL.getPacks().forEach(pack -> {
                                    pack.setPackinglist(existing);  // Set parent reference
                                    existing.getPacks().add(pack);   // Add to collection
                                });
                            }
                        });
            }

            // Add new packing lists
            incoming.stream()
                    .filter(pl -> pl.getId() == null)
                    .forEach(newPL -> {
                        // Set parent reference for new packing list
                        newPL.setContract(this);
                        // Set parent reference for all packs
                        if (newPL.getPacks() != null) {
                            newPL.getPacks().forEach(pack -> pack.setPackinglist(newPL));
                        }
                        this.packingLists.add(newPL);
                    });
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

        if (data.purchase()!= null) {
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

        if (data.modeOfTransport() != null) {
            this.modeOfTransport = data.modeOfTransport();
        }

        if (data.portOfLoading() != null) {
            this.portOfLoading = data.portOfLoading();
        }

        if (data.portOfDelivery() != null) {
            this.portOfDelivery = data.portOfDelivery();
        }

        if (data.weightTolerance() != null) {
            this.weightTolerance = data.weightTolerance();
        }
    }

    public boolean isCreditNote() {
        return checkNote(this, true);
    }


    public boolean isDebitNote() {
        return checkNote(this, false);
    }

    public boolean checkNote(Contract contract, boolean isCreditNote) {
        Logger log = LoggerFactory.getLogger(Contract.class);

        String checkType = isCreditNote ? "CREDIT" : "DEBIT";
        log.info("Checking for {} NOTE", checkType);
        log.info("Process to check if a {} NOTE will be created for contract {}", checkType, contract.orderCode);

        Double weightTolerance = contract.getWeightTolerance();

        if (weightTolerance == null) {
            throw new IllegalArgumentException("Weight tolerance is not defined for the contract.");
        }

        BigDecimal tolerance = BigDecimal.valueOf(weightTolerance).setScale(3, RoundingMode.HALF_UP);

        List<Container> containers = contract.getContainersSummary();

        for (Container container : containers) {
            Double quantityReceived = container.getQuantityReceived();
            Double netWeight = container.getNetWeight();

            if (quantityReceived != null && netWeight != null) {
                BigDecimal received = BigDecimal.valueOf(quantityReceived).setScale(3, RoundingMode.HALF_UP);
                BigDecimal weight = BigDecimal.valueOf(netWeight).setScale(3, RoundingMode.HALF_UP);
                BigDecimal difference = received.subtract(weight).abs();

                log.info("Container Number: {}", container.getContainerNumber());
                log.info("Deal Product ID: {}", container.getDealProduct().getId());
                log.info("Total Quantity received: {}", received);
                log.info("Total Net weight: {}", weight);
                log.info("Difference (received - net weight (abs)): {}", difference);
                log.info("Tolerance: {}", tolerance);

                boolean exceedsTolerance = difference.compareTo(tolerance) > 0;
                boolean isDiscrepancy = isCreditNote
                        ? received.compareTo(weight) < 0
                        : received.compareTo(weight) > 0;

                if (isDiscrepancy && exceedsTolerance) {
                    log.info("A {} NOTE will be created for contract {}", checkType, contract.orderCode);
                    return true;
                }
            }
        }

        log.info("No {} NOTE will be created for contract {}", checkType, contract.orderCode);
        return false;
    }


    @Transient
    public List<Container> getContainersSummary() {
        Map<String, Container> containerMap = new HashMap<>();

        if (this.packingLists != null) {
            for (PackingList packingList : this.packingLists) {
                if (packingList.getPacks() != null) {
                    for (Pack pack : packingList.getPacks()) {
                        String containerNumber = pack.getContainerNumber();
                        DealProduct dealProduct = pack.getDealProduct();

                        if (containerNumber != null && dealProduct != null) {
                            String key = containerNumber + "_" + dealProduct.getId();

                            Container container = containerMap.get(key);
                            if (container == null) {
                                container = new Container();
                                container.setContainerNumber(containerNumber);
                                container.setDealProduct(dealProduct);
                                container.setGrossWeight(0.0);
                                container.setNetWeight(0.0);
                                container.setQuantityReceived(0.0);
                                containerMap.put(key, container);
                            }

                            container.addValues(
                                    pack.getGrossWeight(),
                                    pack.getNetWeight(),
                                    pack.getQuantityReceived()
                            );
                        }
                    }
                }
            }
        }

        return new ArrayList<>(containerMap.values());
    }

}
