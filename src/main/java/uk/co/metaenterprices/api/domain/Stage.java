package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.StageCreateDto;
import uk.co.metaenterprices.api.domain.dto.StageUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.StageTypeEnum;

import java.util.Comparator;
import java.util.List;

@Table(name = "stages")
@Entity(name = "Stage")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String description;
    
    @JoinColumn(name = "stage_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = StageAction.class)
    private List<StageAction> stageActions;
    
    @Enumerated(EnumType.STRING)
    private StageTypeEnum type;
    
    private Long position;
    
    @JoinColumn(name = "stage_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Contract.class)
    private List<Contract> contracts;
    
    private Boolean active;
    
    @Version
    private Long version;

    public Stage(StageCreateDto data) {
        this.description = data.description();
        this.type = data.type();
        this.position = data.position();
        this.contracts = data.contracts();
        this.setActive(true);
    }

    public void updateInfo(StageUpdateDto data) {
        if (data.description() != null) {
            this.description = data.description();
        }
        if (data.description() != null) {
            this.description = data.description();
        }
        if (data.type() != null) {
            this.type = data.type();
        }
        if (data.contracts() != null && !data.contracts().isEmpty()) {
            this.contracts = data.contracts();
        }
    }

    public List<StageAction> getStageActions() {
        return stageActions.stream().sorted(Comparator.comparing(StageAction::getPriority)).toList();
    }
}
