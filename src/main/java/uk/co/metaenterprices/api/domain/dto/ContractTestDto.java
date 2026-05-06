package uk.co.metaenterprices.api.domain.dto;

import lombok.Getter;
import lombok.Setter;
import uk.co.metaenterprices.api.domain.Checklist;
import uk.co.metaenterprices.api.domain.Comment;
import uk.co.metaenterprices.api.domain.GeneratedFile;
import uk.co.metaenterprices.api.domain.PackingList;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Getter@Setter
public class ContractTestDto {

    private Long id;
    private Long stageContractId;
    private String orderCode;
    private String description;
    private String paymentTerms;
    private Optional<String> salesInvoiceNumber;
    private Long salesInvoiceDate;
    private Optional<String> salesOrder;
    private String currency;
    private ContractTypeEnum type;
    private LocalDateTime dueDate;
    private List<String> tags;
    private String qualityCheck;
    private String packing;
    private String suppliesNote;
    private String customerPurchaseOrder;
    private String deliveryTerms;
    private String modeOfPayment;
    private List<GeneratedFile> generatedFiles;
    private List<Long> memberIds;
    private Long stageId;
    private List<Comment> comments;
    private List<Checklist> checklists;
    private List<PackingList> packingLists;
    private Boolean active;
    private Long version;
    private String transportNotes;
    private BigDecimal transportPriceAgreed;
    private String transportSpecialNotes;
    private LocalDateTime loadingDate;
//    private Deal purchase;
//        Deal sale


    
}


