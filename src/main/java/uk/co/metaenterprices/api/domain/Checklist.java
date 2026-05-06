package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Table(name = "checklists")
@Entity(name = "Checklist")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Checklist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @JsonManagedReference
    @JoinColumn(name = "checkitem_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = CascadeType.ALL, targetEntity = Checkitem.class)
    private List<Checkitem> checkItems;
    @JsonBackReference("contract_checklist")
    @JoinColumn(name = "contract_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Contract contract;
    private Boolean active;
    @Version
    private Long version;

}
