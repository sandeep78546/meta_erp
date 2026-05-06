package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.ModelCreateDto;
import uk.co.metaenterprices.api.domain.dto.ModelUpdateDto;

import java.util.List;

@Table(name = "models")
@Entity(name = "Model")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    public String description;
    
    @JsonManagedReference
    @JoinColumn(name = "model_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Stage.class)
    private List<Stage> stages;
    
//    private List<StageDetailDto> stagesAsDtos;
    
    private Boolean active;
    @Version
    private Long version;

    public Model(ModelCreateDto data) {
        this.description = data.description();
        this.stages = data.stages();
        this.setActive(true);
    }
    
    
//    public List<StageDetailDto> getStagesAsDtos () {
//        return stages.stream().map(s -> new StageDetailDto(s)).toList();
//    }

    public void updateInfo(ModelUpdateDto data) {
        if (data.description() != null) {
            this.description = data.description();
        }
        if (data.stages() != null && !data.stages().isEmpty()) {
            this.stages = data.stages();
        }
    }
}
