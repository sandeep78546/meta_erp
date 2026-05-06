package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Contact;

public record ContactSearchDto(
        Long id,
        String name,
        String codeMeta,
        String registration,
        String vat
) {
    public ContactSearchDto(Contact contact) {
        this(
                contact.getId(),
                contact.getName(),
                contact.getCodeMeta(),
                contact.getRegistration(),
                contact.getVat()
        );
    }

 }
