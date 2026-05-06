package uk.co.metaenterprices.api.domain.dto;

import jakarta.validation.constraints.NotBlank;
import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.BankAccount;

import java.util.List;

public record CompanyCreateDto(
        @NotBlank String name,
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
        String logoFile,
        String footerFile,
        String stampFile
) {
}
