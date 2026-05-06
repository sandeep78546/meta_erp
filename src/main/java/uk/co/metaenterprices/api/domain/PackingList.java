package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.PackingListStatusEnum;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeDesSerializer;
import uk.co.metaenterprices.api.infra.config.CustomLocalDateTimeSerializer;

import java.time.LocalDateTime;
import java.util.List;

@Table(name = "packinglists")
@Entity(name = "Packlist")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(of = "id")
public class PackingList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter@Setter
    private Long id;

    @Getter@Setter
    private String deliveryNote;

    @Enumerated(EnumType.STRING)
    @Getter@Setter
    private PackingListStatusEnum status;

    @Temporal(TemporalType.TIMESTAMP)
    @JsonSerialize(using = CustomLocalDateTimeSerializer.class)
    @JsonDeserialize(using = CustomLocalDateTimeDesSerializer.class)
    @Getter@Setter
    private LocalDateTime date;

    @Getter@Setter
    private String billOfLandingNumber;

    @JsonManagedReference
    @OneToMany(mappedBy = "packinglist", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @Getter@Setter
    private List<Pack> packs;

    @JsonBackReference("contract_checklist")
    @JoinColumn(name = "contract_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @Getter@Setter
    private Contract contract;

    @Getter@Setter
    private Boolean active;

    @Getter
    private String sinvNumber;

    @Version
    @Getter @Setter
    @JsonIgnore
    private Long version;


    public void setSinvNumber(String sinvNumber) {
        this.sinvNumber = sinvNumber.trim();
    }
}
