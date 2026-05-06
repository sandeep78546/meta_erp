package uk.co.metaenterprices.api.domain.dto;


import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.BankAccount;
import uk.co.metaenterprices.api.domain.Company;

import java.util.List;

public record CompanyDetailDto(
        Long id,
        String name,
        String code,
        Long countryId,
        String logoUrl,
        String logoFile,
        String footerFile,
        String stampFile,
        List<BankAccount> bankAccounts,
        Address address,
        String companyNumber,
        String vatNumber,
        String phoneNumber,
        String faxNumber,
        String email,
        String webSite,
        String domainName,
        boolean active,
        String eoriNumber,
        String LogoName,
        String footerName,
        String stampName
) {
    public CompanyDetailDto(Company company) {
        this(
                company.getId(),
                company.getName(),
                company.getCode(),
                company.getCountryId(),
                company.getLogoUrl(),
                company.getLogoFile(),
                company.getFooterFile(),
                company.getStampFile(),
                company.getBankAccounts(),
                company.getAddress(),
                company.getCompanyNumber(),
                company.getVatNumber(),
                company.getPhoneNumber(),
                company.getFaxNumber(),
                company.getEmail(),
                company.getWebSite(),
                company.getDomainName(),
                company.isActive(),
                company.getEoriNumber(),
                company.getLogoName(),
                company.getFooterName(),
                company.getStampName()
        );
    }
}
