package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeCreateDto;
import uk.co.metaenterprices.api.domain.dto.PaymentTypeUpdateDto;

import java.io.Serializable;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
@Entity
public class PaymentType implements Serializable{
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotNull
    @NotBlank
    private String description;
    
    @Column(columnDefinition = "boolean default true")    
    private Boolean active;

    public PaymentType(PaymentTypeCreateDto data) {
        this.description = data.description();
        this.active = true;
    }

    public void updateInfo(PaymentTypeUpdateDto data) {
        if (data.description()!= null) {
            this.description = data.description();
        }
        if (this.active!= data.active()) {
            this.active = data.active();
        }
    }
    
}
