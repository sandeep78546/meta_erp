package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;


@Entity
@Getter@Setter
public class DetachedNoteDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "credit_debit_type_id")
    private Long creditDebitTypeId;

    @Column(name = "deal_product_id")
    private Long dealProductId;

    private BigDecimal amount;

    private String container;

    private String complement;

}
