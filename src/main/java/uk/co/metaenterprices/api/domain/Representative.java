package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.RepresentativeTypeEnum;

@Table(name = "representatives")
@Entity(name = "Representative")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Representative {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    private String email;
    
    private String phone;
    
    @Enumerated(EnumType.STRING)
    private RepresentativeTypeEnum type;

    @ManyToOne
    private Department department;

    private String jobTitle;

    private String phone2;

    private String mobile;
    
}
