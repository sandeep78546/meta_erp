package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.ActionTriggerEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.util.List;

@Table(name = "stageactions")
@Entity(name = "StageAction")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class StageAction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
//    @JsonManagedReference
    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "action_id", referencedColumnName = "id")
    private Action action;
    
    @Enumerated(EnumType.STRING)
    private ActionTriggerEnum triggerType;
    
    private Integer priority;

    @ElementCollection
    @Enumerated(EnumType.STRING)
    private List<ContractTypeEnum> contractTypesNotAllowed;



}
