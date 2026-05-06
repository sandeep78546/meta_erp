package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.ContactCreateDto;
import uk.co.metaenterprices.api.domain.dto.ContactUpdateDto;

import java.io.Serializable;
import java.util.List;

@Table(name = "contacts")
@Entity(name = "Contact")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
//@JsonIdentityInfo(generator= ObjectIdGenerators.PropertyGenerator.class, property="productIds")
public class Contact implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private String initials;
    @ElementCollection
    private List<Long> typeIds;
    private Long companyId;
    private String vat;
    private String registration;
    private String codeMeta;
    private String currency;
    private Long countryId;
    private String website;
    private String additionalInformation;
    private String eoriNumber;

    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = BankAccount.class)
    private List<BankAccount> bankAccounts;

    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = Address.class)
    private List<Address> addresses;

    @ElementCollection
    private List<Long> productIds;

    @ManyToOne
    @JoinColumn(name = "language_id")
    private Language language;

    private Boolean active;


    public Contact(ContactCreateDto data) {
        this.name = data.name();
        this.initials = data.initials();
        this.typeIds = data.typeIds();
        this.companyId = data.companyId();
        this.vat = data.vat();
        this.registration = data.registration();
        this.currency = data.currency();
        this.countryId = data.countryId();
        this.bankAccounts = data.bankAccounts();
        this.addresses = data.addresses();
        this.productIds = data.productIds();
        this.language = data.language();
        this.setActive(true);
        this.website = data.website();
        this.additionalInformation = data.additionalInformation();
        this.eoriNumber = data.eoriNumber();
    }

    public void updateInfo(ContactUpdateDto data) {
        if (!data.name().isEmpty()) {
            this.name = data.name();
        }
        if (data.initials() != null) {
            this.initials = data.initials();
        }
        if (data.typeIds() != null && !data.typeIds().isEmpty()) {
            this.typeIds = data.typeIds();
        }
        if (data.companyId() != null) {
            this.companyId = data.companyId();
        }
        if (data.vat() != null) {
            this.vat = data.vat();
        }
        if (data.registration() != null) {
            this.registration = data.registration();
        }
        if (data.currency() != null) {
            this.currency = data.currency();
        }
        if (data.countryId() != null) {
            this.countryId = data.countryId();
        }
        if (data.bankAccounts() != null) {
            this.bankAccounts = data.bankAccounts();
        }
        if (data.addresses() != null && !data.addresses().isEmpty()) {
            this.addresses = data.addresses();
        }
        if (data.productIds() != null && !data.productIds().isEmpty()) {
            this.productIds = data.productIds();
        }
        if (data.language() != null) {
            this.language = data.language();
        }
        if (data.active() != null) {
            this.active = data.active();
        }
        if (data.website() != null) {
            this.website = data.website();
        }
        if (data.additionalInformation() != null) {
            this.additionalInformation = data.additionalInformation();
        }
        if (data.eoriNumber() != null) {
            this.eoriNumber = data.eoriNumber();
        }
    }
}
