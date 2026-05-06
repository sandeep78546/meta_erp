package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import org.jboss.aerogear.security.otp.api.Base32;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import uk.co.metaenterprices.api.domain.dto.UserCreateDto;
import uk.co.metaenterprices.api.domain.dto.UserUpdateDto;

import java.util.Collection;
import java.util.List;

@Table(name = "users")
@Entity(name = "User")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String displayName;
    private String photoUrl;
    @Lob
    @Column(name="signatureFile",columnDefinition="LONGBLOB")
    private String signatureFile;
    @Column(name="signature_file_name")
    private String signatureFileName;
    private String occupation;
    private String username;
    private String password;
    private Boolean active;
    private String role;
    @JoinColumn(name = "user_id")
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Permission.class)
    private List<Permission> permissions;

    private String secret;

    private Boolean enable2fa;

    private Long archiveSignatureId;
    @Version
    Long version;

    public User(UserCreateDto data) {
        this.name = data.name();
        this.displayName = data.displayName();
        this.occupation = data.occupation();
        this.username = data.username();
        this.password = data.password();
        this.active = true;
        this.role = data.role();
        this.permissions = data.permissions();
        this.secret = Base32.random();
    }

    public void updateInfo(UserUpdateDto data) {
        if (data.name() != null) {
            this.name = data.name();
        }
        if (data.displayName() != null) {
            this.displayName = data.displayName();
        }
        if (data.username() != null) {
            this.username = data.username();
        }
        if (data.occupation() != null) {
            this.occupation = data.occupation();
        }
        if (data.active() != this.active) {
            this.active = data.active();
        }
        if (data.role() != null) {
            this.role = data.role();
        }
        if (data.enable2fa() != null) {
            this.enable2fa = data.enable2fa();
        }
        if (data.permissions() != null && !data.permissions().isEmpty()) {
            this.permissions = data.permissions();
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
