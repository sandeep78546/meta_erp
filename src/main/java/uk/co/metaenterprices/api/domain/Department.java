package uk.co.metaenterprices.api.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import uk.co.metaenterprices.api.domain.dto.DepartmentDto;

@Entity
@Getter@Setter
@NoArgsConstructor
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String description;
    private boolean active;

    public Department(DepartmentDto data) {
        this.description = data.description();
        this.active = true;
    }

    public void updateInfo(DepartmentDto data){
        if (data.description() != null) {
            this.description = data.description();
        }
        if (this.active != data.active()) {
            this.active = data.active();
        }
    }


}