package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.enumarated.AccessTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

@Table(name = "access")
@Entity(name = "Access")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Access {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Enumerated(EnumType.STRING)
    private ModuleEnum module;
    @Enumerated(EnumType.STRING)
    private AccessTypeEnum accessType;
    private Boolean active;
    @JsonBackReference(value = "accessgroup_accesslist")
    @JoinColumn(name = "accessgroup_id")
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private AccessGroup accessGroup;
    @Version
    private Long version;

}
