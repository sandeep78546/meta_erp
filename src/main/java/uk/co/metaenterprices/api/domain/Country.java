package uk.co.metaenterprices.api.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.CountryCreateDto;
import uk.co.metaenterprices.api.domain.dto.CountryUpdateDto;

import java.util.List;

@Table(name = "countries")
@Entity(name = "Country")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Country {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String alpha2;
    private String alpha3;
    private String region;
    private String subRegion;
    private String intermediateRegion;
    private String currencyName;
    private String currencyCode;
    private String currencySymbol;
    @JsonIgnore
    @JoinColumn(name = "country_company_id")
    @OneToMany(fetch = FetchType.LAZY, targetEntity = Company.class)
    private List<Company> companies;
    private Float vat;
    private boolean active;
    @Version
    Long version;

    public Country(CountryCreateDto data) {
        this.name = data.name();
        this.alpha2 = data.alpha2();
        this.alpha3 = data.alpha3();
        this.region = data.region();
        this.subRegion = data.subRegion();
        this.intermediateRegion = data.intermediateRegion();
        this.currencyName = data.currencyName();
        this.currencyCode = data.currencyCode();
        this.currencySymbol = data.currencySymbol();
        this.vat = data.vat();
        this.active = true;
    }

    public void updateInfo(CountryUpdateDto data) {
        if (data.name() != null && !data.name().isEmpty()) {
            this.name = data.name();
        }
        if (data.alpha2() != null && !data.alpha2().isEmpty()) {
            this.alpha2 = data.alpha2();
        }
        if (data.alpha3() != null && !data.alpha3().isEmpty()) {
            this.alpha3 = data.alpha3();
        }
        if (data.region() != null && !data.region().isEmpty()) {
            this.region = data.region();
        }
        if (data.subRegion() != null && !data.subRegion().isEmpty()) {
            this.subRegion = data.subRegion();
        }
        if (data.intermediateRegion() != null && !data.intermediateRegion().isEmpty()) {
            this.intermediateRegion = data.intermediateRegion();
        }
        if (data.currencyName() != null && !data.currencyName().isEmpty()) {
            this.currencyName = data.currencyName();
        }
        if (data.currencyCode() != null && !data.currencyCode().isEmpty()) {
            this.currencyCode = data.currencyCode();
        }
        if (data.currencySymbol() != null && !data.currencySymbol().isEmpty()) {
            this.currencySymbol = data.currencySymbol();
        }
        if (data.vat() != null) {
            this.vat = data.vat();
        }
        if (data.active() != this.active) {
            this.active = data.active();
        }
    }
}
