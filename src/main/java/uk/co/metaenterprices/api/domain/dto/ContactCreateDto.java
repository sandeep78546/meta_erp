package uk.co.metaenterprices.api.domain.dto;

import jakarta.validation.constraints.NotBlank;
import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.BankAccount;
import uk.co.metaenterprices.api.domain.Language;

import java.util.List;

public record ContactCreateDto(
        @NotBlank
        String name,
        String initials,
        List<Long> typeIds,
        Long companyId,
        String vat,
        String registration,
        String currency,
        Long countryId,
        List<BankAccount> bankAccounts,
        String codeMeta,
        List<Address> addresses,
        List<Long> productIds,
        Language language,
        String website,
        String additionalInformation,
        String eoriNumber
) {
}
