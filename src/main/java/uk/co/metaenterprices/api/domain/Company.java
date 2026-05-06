package uk.co.metaenterprices.api.domain;

import jakarta.persistence.*;
import lombok.*;
import uk.co.metaenterprices.api.domain.dto.CompanyCreateDto;
import uk.co.metaenterprices.api.domain.dto.CompanyUpdateDto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Table(name = "companies")
@Entity(name = "Company")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@EqualsAndHashCode(of = "id")
public class Company implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String name;
    
    private String code;
    
    private Long countryId;
    
    private String logoUrl;

    @Lob
    @Column(name="logo_file",columnDefinition="LONGBLOB")
    private String logoFile;

    private String logoName;
    
    private String companyNumber;
    
    private String vatNumber;
    
    private String phoneNumber;
    
    private String faxNumber;
    
    private String email;
    
    private String webSite;

    private String domainName;

    //@Lob
    //@Column(name="footer",columnDefinition="LONGBLOB")
    private String footer;

    @Lob
    @Column(name="footer_file",columnDefinition="LONGBLOB")
    private String footerFile;

    private String footerName;
    
    @OneToOne(cascade={CascadeType.PERSIST, CascadeType.MERGE})
    private Address address;
    
    @OneToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE}, targetEntity = BankAccount.class)
    private List<BankAccount> bankAccounts = new ArrayList<BankAccount>();
    
    private boolean active;

    private String eoriNumber;

    private int salesInvoiceNumber;

    @Lob
    @Column(name="stamp_file",columnDefinition="LONGBLOB")
    private String stampFile;

    private String stampName;

    private Long archiveStampId;

    private Long archiveFooterId;

    private Long archiveLogoId;
    
    public Company(CompanyCreateDto data) {
        this.name = data.name();
        this.code = data.code();
        this.countryId = data.countryId();
        this.logoUrl = data.logoUrl();
        this.bankAccounts = data.bankAccounts();
        this.address = data.address();
        this.companyNumber = data.companyNumber();
        this.vatNumber = data.vatNumber();
        this.phoneNumber = data.phoneNumber();
        this.faxNumber = data.faxNumber();
        this.email = data.email();
        this.webSite = data.webSite();
        this.domainName = data.domainName();
        this.active = true;
        this.eoriNumber = data.eoriNumber();
    }

   public void updateInfo(CompanyUpdateDto data) {
    this.name = !data.name().isEmpty() ? data.name() : this.name;
    this.code = !data.code().isEmpty() ? data.code() : this.code;
    this.countryId = data.countryId() != null ? data.countryId() : this.countryId;
    this.logoUrl = data.logoUrl() != null ? data.logoUrl() : this.logoUrl;
    this.bankAccounts = (data.bankAccounts() != null && !data.bankAccounts().isEmpty()) ? data.bankAccounts() : this.bankAccounts;
    this.address = data.address() != null ? data.address() : this.address;
    this.companyNumber = data.companyNumber() != null ? data.companyNumber() : this.companyNumber;
    this.vatNumber = data.vatNumber() != null ? data.vatNumber() : this.vatNumber;
    this.phoneNumber = data.phoneNumber() != null ? data.phoneNumber() : this.phoneNumber;
    this.faxNumber = data.faxNumber() != null ? data.faxNumber() : this.faxNumber;
    this.email = data.email() != null ? data.email() : this.email;
    this.webSite = data.webSite() != null ? data.webSite() : this.webSite;
    this.domainName = data.domainName() != null ? data.domainName() : this.domainName;
    this.active = data.active() != this.active ? data.active() : this.active;
    this.eoriNumber = data.eoriNumber() != null ? data.eoriNumber() : this.eoriNumber;
}
}
