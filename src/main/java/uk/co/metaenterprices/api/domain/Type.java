package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.TypeCreateDto;
import uk.co.metaenterprices.api.domain.dto.TypeUpdateDto;

@Table(name = "types")
@Entity(name = "Type")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Type {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private Boolean active;

    public Type(TypeCreateDto data) {
        this.name = data.name();
        this.active = true;
    }

    public void updateInfo(TypeUpdateDto data){
        if (data.name() != null) {
            this.name = data.name();
        }
    }


}