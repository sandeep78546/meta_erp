package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Address;
import uk.co.metaenterprices.api.domain.BankAccount;
import uk.co.metaenterprices.api.domain.Contact;
import uk.co.metaenterprices.api.domain.Language;

import java.util.List;

public record ContactDetailDto(
        Long id,
        String name,
        String initials,
        List<Long> typeIds,
        Long companyId,
        String vat,
        String registration,
        String currency,
        String codeMeta,
        Long countryId,
        List<BankAccount> bankAccounts,
        List<Address> addresses,
        List<Long> productIds,
        Language language,
        Boolean active,
        String website,
        String additionalInformation,
        String eoriNumber
) {

    public ContactDetailDto(Contact contact) {
        this(
                contact.getId(),
                contact.getName(),
                contact.getInitials(),
                contact.getTypeIds(),
                contact.getCompanyId(),
                contact.getVat(),
                contact.getRegistration(),
                contact.getCurrency(),
                contact.getCodeMeta(),
                contact.getCountryId(),
                contact.getBankAccounts(),
                contact.getAddresses(),
                contact.getProductIds(),
                contact.getLanguage(),
                contact.getActive(),
                contact.getWebsite(),
                contact.getAdditionalInformation(),
                contact.getEoriNumber());
    }
}
