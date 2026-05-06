package uk.co.metaenterprices.api.domain.dto;

import jakarta.validation.constraints.NotNull;
import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.BankAccount;
import uk.co.metaenterprices.api.domain.Company;

import java.util.List;

public record CompanyUpdateDto(
        @NotNull Long id,
        String name,
        String code,
        Long countryId,
        String logoUrl,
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
    public CompanyUpdateDto(Company company) {
        this(
                company.getId(),
                company.getName(),
                company.getCode(),
                company.getCountryId(),
                company.getLogoUrl(),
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
