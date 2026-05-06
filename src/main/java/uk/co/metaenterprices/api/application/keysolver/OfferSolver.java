package uk.co.metaenterprices.api.application.keysolver;


import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.OfferTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class OfferSolver implements Solver {

    private final Map<String, String> replacements = new HashMap<>();

    private Offer offer;
    private HttpServletRequest request;

    private User user;

    private final ContractRepository contractRepository;
    private final CountryRepository countryRepository;
    private final UserService userService;

    String currency = "";

    private final String breakLine = "<br/>";

    public OfferSolver(
            ContractRepository contractRepository,
            UserService userService,
            CountryRepository countryRepository
    ) {
        this.contractRepository = contractRepository;
        this.userService = userService;
        this.countryRepository = countryRepository;
    }

    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);
        Company metaCompany = null;
        Address metaCompanyAddress = null;
        Country metaCompanyCountry = null;
        Contact contact = null;
        Address address = null;
        Country country = null;


        if (offer.getType().equals(OfferTypeEnum.BUY)) {
            metaCompany = offer.getPurchase().getMetaCompany();
            metaCompanyAddress = offer.getPurchase().getMetaCompany().getAddress();
            metaCompanyCountry = countryRepository.getReferenceById(offer.getPurchase().getMetaCompany().getCountryId());
            contact = offer.getPurchase().getContact();
            address = offer.getPurchase().getAddress();
            country = offer.getPurchase().getAddress().getCountry();

            currency = offer.getPurchase().getCurrency().getEncodeHtmlSymbol();

            replacements.put("{offer_type}", "Buy");
            replacements.put("{offer_buyer_name}", offer.getPurchase().getMetaCompany().getName() != null ? offer.getPurchase().getMetaCompany().getName() : "");
            replacements.put("{offer_seller_name}", offer.getPurchase().getContact().getName() != null ? offer.getPurchase().getContact().getName() : "");
            replacements.put("[{offer_dealproduct_description}]", getDealProductsDescription(offer.getPurchase()));
            replacements.put("{offer_incoterm}", offer.getPurchase().getIncoterms() != null ? offer.getPurchase().getIncoterms() : "");
            replacements.put("{offer_to}", offer.getPurchase().getContact().getName() != null ? offer.getPurchase().getContact().getName() : "");
        }

        if (offer.getType().equals(OfferTypeEnum.SELL)) {
            metaCompany = offer.getSale().getMetaCompany();
            metaCompanyAddress = offer.getSale().getMetaCompany().getAddress();
            metaCompanyCountry = countryRepository.getReferenceById(offer.getSale().getMetaCompany().getCountryId());
            contact = offer.getSale().getContact();
            address = offer.getSale().getAddress();
            country = offer.getSale().getAddress().getCountry();

            currency = offer.getSale().getCurrency().getEncodeHtmlSymbol();

            replacements.put("{offer_type}", "Sales");
            replacements.put("{offer_seller_name}", offer.getSale().getMetaCompany().getName() != null ? offer.getSale().getMetaCompany().getName() : "");
            replacements.put("{offer_buyer_name}", offer.getSale().getContact().getName() != null ? offer.getSale().getContact().getName() : "");
            replacements.put("[{offer_dealproduct_description}]", getDealProductsDescription(offer.getSale()));
            replacements.put("{offer_incoterm}", offer.getSale().getIncoterms() != null ? offer.getSale().getIncoterms() : "");
            replacements.put("{offer_to}", offer.getSale().getContact().getName() != null ? offer.getSale().getContact().getName() : "");
        }

        user = userService.findUserByToken(request);

        solverHelper.putValue("{company_url_logo}", String.valueOf(metaCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}",metaCompany.getName());
        solverHelper.putValue("{meta_company_number}", metaCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", metaCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", metaCompanyAddress.getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", metaCompanyAddress.getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", metaCompanyAddress.getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", metaCompanyAddress.getCity());
        solverHelper.putValue("{meta_company_address_state}", metaCompanyAddress.getState());
        solverHelper.putValue("{meta_company_country}", metaCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", metaCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", metaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", metaCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", metaCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", metaCompany.getEoriNumber());

        replacements.put("{offer_contact_name}", contact.getName() != null ? contact.getName() : "");
        replacements.put("{offer_contact_line1}", address.getAddressLine1() != null ? address.getAddressLine1() : "");
        replacements.put("{offer_contact_line2}", address.getAddressLine2() != null ? address.getAddressLine2() : "");
        replacements.put("{offer_contact_address_postal_code}", address.getPostalCode() != null ? address.getPostalCode() : "");
        replacements.put("{offer_contact_address_city}", address.getCity() != null ? address.getCity() : "");
        replacements.put("{offer_contact_address_state}", address.getState() != null ? address.getState() : "");
        replacements.put("{offer_contact_country}", country.getName() != null ? country.getName() : "");

        replacements.put("{offer_subject}", offer.getSubject() != null ? offer.getSubject() : "");
        replacements.put("{offer_date}", (offer.getDueDate() != null ? offer.getDueDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : ""));
        replacements.put("{delivery_plan}", offer.getDeliveryPlan() != null ? offer.getDeliveryPlan() : "");

        // if (offer.getType().equals(OfferTypeEnum.BUY)) {

        // }

        // if (offer.getType().equals(OfferTypeEnum.SELL)) {

        // }

        replacements.put("[{offer_products}]", calculateLmePrice());

        replacements.put("{company_url_footer}", metaCompany.getArchiveFooterId() != null ? String.valueOf(metaCompany.getArchiveFooterId()) : "");
        replacements.put("{offer_quotational_period}", offer.getQuotationalPeriod() != null ? offer.getQuotationalPeriod() : "");
        replacements.put("{offer_payment_description}", offer.getPaymentDescription() != null ? offer.getPaymentDescription() : "");
        replacements.put("{offer_weights}", offer.getWeights() != null ? offer.getWeights() : "");
        replacements.put("{offer_terms}", offer.getTerms() != null ? offer.getTerms() : "");

        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    private String getDealProductsAddDescroption(Deal deal) {
        StringBuilder sb = new StringBuilder();
        for (DealProduct dealProduct : deal.getProducts()) {
            sb.append("- ").append(dealProduct.getAddDescription());
            sb.append("\n");
        }
        return sb.toString();
    }

    private String getDealProductsDescription(Deal deal) {
        StringBuilder sb = new StringBuilder();
        for (DealProduct dealProduct : deal.getProducts()) {
            sb.append(String.format(" - %s / %s / %s %s", dealProduct.getProduct().getSymbol(), dealProduct.getProduct().getName(), dealProduct.getDescription(), breakLine));
        }
        return sb.toString();
    }

    private String calculateLmePrice() {
        StringBuilder sb = new StringBuilder();

        Deal deal = (offer.getType().equals(OfferTypeEnum.BUY) ? offer.getPurchase() : offer.getSale());

        String currency = deal.getCurrency().getEncodeHtmlSymbol();
        int line = 0;

        for (DealProduct dp : deal.getProducts()) {

            String symbol = dp.getProduct() != null ? dp.getProduct().getSymbol() : null;
            String uom = dp.getUom() != null ? dp.getUom() : "";
            double premium = dp.getPremium() != null ? dp.getPremium() : 0.0;
            float lmePrice = dp.getLmePrice() != null ? dp.getLmePrice().floatValue() : 0f;
            float lmePricePercentage = dp.getLmePricePercentage() != null ? dp.getLmePricePercentage() : 0f;


            if (lmePrice == 0 && lmePricePercentage == 100F) {
                if(premium != 0) {
                    sb.append(String.format("%s %s%.2f/%s + LME %s", symbol, currency, premium, uom, breakLine));
                } else {
                    sb.append(String.format("%s %s %.2f/%s + LME %s", symbol, currency, premium, uom, breakLine));
                }

            }

            if (lmePrice != 0 && lmePricePercentage == 100F) {
                double total = lmePrice + premium;
                if(premium != 0) {
                    sb.append(String.format("%s %s%.2f + %s%.2f = %.2f/%s %s", symbol, currency, premium, currency, lmePrice, total, uom, breakLine));
                } else {
                    sb.append(String.format("%s %s%.2f/%s %s", symbol, currency, lmePrice, uom, breakLine));
                }
            }

            if (lmePrice == 0 && lmePricePercentage != 100F) {

                if(premium != 0) {
                    sb.append(String.format("%s %s%.2f + %.2f%% of LME %s", symbol, currency, premium, lmePricePercentage, breakLine));
                } else {
                    sb.append(String.format("%s %.2f%% of LME %s", symbol, lmePricePercentage, breakLine));
                }
                // sb.append(symbol).append(" - ").append(premium != 0 ? currency + " " + premium + " + " : " ").append(lmePricePercentage).append("% of LME").append("<br/>");
            }

            if (lmePrice != 0 && lmePricePercentage != 100F) {
                double total = (lmePrice * (lmePricePercentage/100)) + premium;
                // sb.append(symbol).append(" - ").append(premium != 0 ? currency + " " + premium + " + " : " ").append(lmePricePercentage).append("% of ").append(currency).append(" ").append(lmePrice).append(" = ").append(currency).append(" ").append(total).append("<br/>");

                if(premium != 0) {
                    sb.append(String.format("%s %s%.2f + %.2f%% of %s%.2f = %s%.2f/%s %s", symbol, currency, premium, lmePricePercentage,currency, lmePrice, currency, total, uom, breakLine));
                } else {
                    sb.append(String.format("%s %.2f%% of %s%.2f = %s%.2f/%s %s", symbol, lmePricePercentage, currency, lmePrice, currency, total, uom, breakLine));
                }
            }
            sb.append(String.format("basis %s %s",deal.getIncoterms(), breakLine));
            if( line < deal.getProducts().size()) sb.append(String.format("%s", breakLine));

            line++;
        }

        return sb.toString();
    }


    private void castObjects(Object... objects) {
        for (Object o : objects) {
            if (o instanceof Offer) {
                this.offer = (Offer) o;
            }//if
            if (o instanceof HttpServletRequest) {
                this.request = (HttpServletRequest) o;
            }//if
        }//for
    }


}
