package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.AddressCreateDto;
import uk.co.metaenterprices.api.domain.dto.AddressUpdateDto;

import java.util.List;


@Table(name = "addresses")
@Entity(name = "Address")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Address {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String addressName;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String state;
    private String postalCode;
    private String postalBox;
    private Boolean active;
    private String forGoogleMapsSearch;
    
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Representative> representatives;
    
    @ManyToOne
    @JoinColumn(name = "country_id")
    private Country country;
    
    public Address(AddressCreateDto data) {
        this.addressName = data.addressName();
        this.addressLine1 = data.addressLine1();
        this.addressLine2 = data.addressLine2();
        this.city = data.city();
        this.state = data.state();
        this.postalCode = data.postalCode();
        this.postalBox = data.postalBox();
        this.forGoogleMapsSearch = data.forGoogleMapsSearch();
        this.representatives = data.representatives();
        this.active = true;
    }

    public void updateInfo(AddressUpdateDto data) {

        if (data.addressName() != null) {
            this.addressName = data.addressName();
        }
        if (data.addressLine1() != null) {
            this.addressLine1 = data.addressLine1();
        }
        if (data.addressLine2() != null) {
            this.addressLine2 = data.addressLine2();
        }
        if (data.city() != null) {
            this.city = data.city();
        }
        if (data.state() != null) {
            this.state = data.state();
        }
        if (data.postalCode() != null) {
            this.postalCode = data.postalCode();
        }
        if (data.postalBox() != null) {
            this.postalBox = data.postalBox();
        }
        if (data.active() != null) {
            this.active = data.active();
        }
        if (data.forGoogleMapsSearch() != null) {
            this.forGoogleMapsSearch = data.forGoogleMapsSearch();
        }

        if (data.representatives() != null) {
            this.representatives = data.representatives();
        }

    }
}
