package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Table(name = "permissions")
@Entity(name = "Permission")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @JsonIgnore
    @JoinColumn(name = "user_id")
    @ManyToOne
    private User user;
    
    @ManyToOne
    private Company company;
    
    @JoinColumn(name = "accessgroup_id")
    @ManyToOne
    private AccessGroup accessGroup;
}
