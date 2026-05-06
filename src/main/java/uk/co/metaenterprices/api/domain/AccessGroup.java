package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.AccessGroupCreateDto;
import uk.co.metaenterprices.api.domain.dto.AccessGroupUpdateDto;

import java.util.List;

@Table(name = "accessgroups")
@Entity(name = "AccessGroup")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class AccessGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @JsonManagedReference(value = "accessgroup_accesslist")
    @JoinColumn(name = "accessgroup_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Access.class)
    private List<Access> accessList;
    @JsonIgnore
    @JoinColumn(name = "accessgroup_id")
    @OneToMany(fetch = FetchType.LAZY, targetEntity = Permission.class)
    private List<Permission> permissions;
    private Boolean active;
    @Version
    private Long version;

    public AccessGroup(AccessGroupCreateDto data) {
        this.name = data.name();
        this.accessList = data.accessList();
        this.active = true;
    }

    public void updateInfo(AccessGroupUpdateDto data) {
        if (data.name() != null) {
            this.name = data.name();
        }

        if (data.accessList() != null && !data.accessList().isEmpty()) {
            this.accessList = data.accessList();
        }
        if (data.active() != this.active) {
            this.active = data.active();
        }
    }
}
