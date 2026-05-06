package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.*;

import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

public record DealDto(
        Long id,
        CompanyListDto metaCompany,
        Representative metaRepresentative,
        Contact contact,
        Representative contactRepresentative,
        Address address,
        Address shippingAddress,
        List<DealProduct> products,
        BankAccount paymentAccount,
        Currency currency,
        PaymentType paymentType,
        PaymentTermsType paymentTermsType,
        Double dollarConvertionRate,
        String paymentTerms,
        String incoterms,
        Offer offer,
        Long paymentDate,
        String externalOrderNumber,
        Double advancedPayment,
        String notes,
        String creditNoteText,
        String debitNoteText,
        Country countryOfOrigin
) {

    public DealDto(Deal deal) {
        this(deal.getId(),
                new CompanyListDto(deal.getMetaCompany()),
                deal.getMetaRepresentative(),
                deal.getContact(),
                deal.getContactRepresentative(),
                deal.getAddress(),
                deal.getShippingAddress(),
                deal.getProducts(),
                deal.getPaymentAccount(),
                deal.getCurrency(),
                deal.getPaymentType(),
                deal.getPaymentTermsType(),
                deal.getDollarConvertionRate(),
                deal.getPaymentTerms(),
                deal.getIncoterms(),
                deal.getOffer(),
                (Optional.ofNullable(deal.getPaymentDate()).isPresent()) ? (deal.getPaymentDate().toEpochSecond(ZoneOffset.UTC)) : null,
                deal.getExternalOrderNumber(),
                deal.getAdvancedPayment(),
                deal.getNotes(),
                deal.getCreditNoteText(),
                deal.getDebitNoteText(),
                deal.getCountryOfOrigin()
                );
    }


}