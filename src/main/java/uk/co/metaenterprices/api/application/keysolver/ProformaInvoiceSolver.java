package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.PricingTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ProformaInvoiceSolver implements Solver {

    private Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private User user;

    private HttpServletRequest request;

    private final ContactRepository contactRepository;

    private final AddressRepository addressRepository;

    private final CountryRepository countryRepository;

    private final CompanyRepository companyRepository;

    private final TemplateRepository templateRepository;

    private final ContractRepository contractRepository;

    private final ContractService contractService;

    private final UserService userService;

    private BigDecimal amount = BigDecimal.ZERO;

    private Set<String> productCodes = new HashSet<>();


    public ProformaInvoiceSolver(ContactRepository contactRepository,
                                 AddressRepository addressRepository,
                                 CountryRepository countryRepository,
                                 CompanyRepository companyRepository,
                                 TemplateRepository templateRepository,
                                 ContractRepository contractRepository,
                                 ContractService contractService, UserService userService) {

        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.templateRepository = templateRepository;
        this.contractRepository = contractRepository;
        this.contractService = contractService;
        this.userService = userService;

    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        currencyFormat.setRoundingMode(RoundingMode.HALF_UP);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat percFormat = new DecimalFormat(" 0.##");
        percFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        Contact sellerContact = contract.getSale().getContact();
        Address sellerAddress = contract.getSale().getAddress();
        Country sellerCountry = sellerAddress.getCountry();
        //Contact buyerContact = contract.getPurchase().getContact();
        //Address buyerAddress = contract.getPurchase().getAddress();
        Company salesCompany = contract.getSale().getMetaCompany();
        ;
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(salesCompany.getCountryId());
        user = userService.findUserByToken(request);
        boolean salesCompanyBankAccountIsNull = (contract.getSale().getPaymentAccount() == null);

        if (contract.getSalesInvoiceNumber() == null || contract.getSalesInvoiceNumber().isEmpty()) {
            contractService.generateSalesInvoiceNumber(contract, salesCompany);
        }

        solverHelper.putValue("{company_url_logo}", String.valueOf(salesCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}", salesCompany.getName());
        solverHelper.putValue("{meta_company_number}", salesCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", salesCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", salesCompany.getAddress().getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", salesCompany.getAddress().getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", salesCompany.getAddress().getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", salesCompany.getAddress().getCity());
        solverHelper.putValue("{meta_company_address_state}", salesCompany.getAddress().getState());
        solverHelper.putValue("{meta_company_country}", saleMetaCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", salesCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", salesCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", salesCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", salesCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", salesCompany.getEoriNumber());

        replacements.put("{contract_seller_contact_id}", sellerContact.getId().toString());
        solverHelper.putValue("{contract_seller_external_order_number}", contract.getSale().getExternalOrderNumber());
        solverHelper.putValue("{contract_mode_of_transport}", contract.getModeOfTransport());
        replacements.put("{contract_sales_offer_code}", (contract.getSale().getOffer() != null) ? contract.getSale().getOffer().getOrderCode() : "");

        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");

        replacements.put("{contract_seller_name}", (sellerContact.getName() != null) ? sellerContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (sellerAddress.getAddressLine1() != null) ? sellerAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (sellerAddress.getAddressLine2() != null) ? sellerAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_city}", (sellerAddress.getCity() != null) ? sellerAddress.getCity() : "");
        replacements.put("{contract_seller_address_postal_code}", (sellerAddress.getPostalCode() != null) ? sellerAddress.getPostalCode() : "");
        replacements.put("{contract_seller_address_state}", (sellerAddress.getState() != null) ? sellerAddress.getState() : "");
        replacements.put("{contract_seller_address_country}", (sellerCountry.getName() != null) ? sellerCountry.getName() : "");

        replacements.put("{contract_delivery_terms}", contract.getSale().getIncoterms() != null ? contract.getSale().getIncoterms() : "");

        replacements.put("{contract_country_of_delivery}", (contract.getSale().getAddress().getCountry() != null) ? (contract.getSale().getAddress().getCountry().getName()) : "");


        Country countryOfOrigin = contractService.getCountryOfOrigin(contract);
        replacements.put("{contract_country_of_origin}", (countryOfOrigin != null ? countryOfOrigin.getName() : ""));

        contractService.generateSalesInvoiceNumber(contract, salesCompany);

        replacements.put("{contract_sales_invoice_number}", contract.getProformaInvoiceNumberFormatted() != null ? contract.getProformaInvoiceNumberFormatted() : "");
        replacements.put("{contract_sales_invoice_date}", contract.getSalesInvoiceDate() != null ? contract.getSalesInvoiceDate().format(formatter) : "");

        replacements.put("{contract_seller_registration}", (sellerContact.getRegistration() != null ? sellerContact.getRegistration() : ""));

        replacements.put("{contract_sales_order}", (contract.getSalesOrder() != null) ? contract.getSalesOrder() : "");

        replacements.put("[{proforma_invoice:product_proforma_invoice}]", subTemplateProformaInvoice(contract));

        replacements.put("{product_proforma_invoice_total}", currency + " " + currencyFormat.format(amount.setScale(2, RoundingMode.HALF_UP)));
        if (contract.getSale().getAddress().getCountry().getVat() != null) {
            Float vat = contract.getSale().getAddress().getCountry().getVat();
            BigDecimal vatPercentage = BigDecimal.valueOf(vat).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
            replacements.put("{product_proforma_invoice_total_vat}", currency + " " + currencyFormat.format(amount.multiply(vatPercentage).setScale(2, RoundingMode.HALF_UP)));

            replacements.put("{product_proforma_invoice_total_with_vat}", currency + " " + currencyFormat.format(amount.multiply(BigDecimal.ONE.add(vatPercentage)).setScale(2, RoundingMode.HALF_UP)));
            replacements.put("{country_of_delivery_vat_rate}", percFormat.format(vat).concat("%"));
        } else {
            //replacements.put("{product_proforma_invoice_total_vat}", currency + " " + currencyFormat.format(0));
            replacements.put("{product_proforma_invoice_total_vat}", currency + " " + currencyFormat.format(BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)));

            replacements.put("{product_proforma_invoice_total_with_vat}", currency + " " + currencyFormat.format(amount.setScale(2, RoundingMode.HALF_UP)));
        }


        if (contract.getSale().getPaymentTerms() != null && contract.getSale().getPaymentType() != null) {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType() != null) ? contract.getSale().getPaymentType().getDescription() + " " + contract.getSale().getPaymentTerms() : "");
        } else {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType().getDescription() != null) ? contract.getSale().getPaymentType().getDescription() : "");
        }

        replacements.put("{contract_sales_company_bank_account_name}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getName()));
        replacements.put("{contract_sales_company_bank_account_number}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getAccountNumber()));
        replacements.put("{contract_sales_company_bank_account_sort_code}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSortCode()));
        replacements.put("{contract_sales_company_bank_account_iban}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getIban()));
        replacements.put("{contract_sales_company_bank_account_swift}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSwift()));

        replacements.put("{contract_sales_notes}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getNotes()));

        replacements.put("{company_url_footer}", String.valueOf(salesCompany.getArchiveFooterId()));

        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    private void castObjects(Object... objects) {
        for (Object o : objects) {
            if (o instanceof Contract) {
                this.contract = (Contract) o;
            }//if
            if (o instanceof HttpServletRequest) {
                this.request = (HttpServletRequest) o;
            }//if
        }//for
    }


    public String subTemplateProformaInvoice(Contract contract) throws Exception {
        String methodName = new Object() {
        }
                .getClass()
                .getEnclosingMethod()
                .getName();

        log.info("Executando SUB TEMPLATE {} ", methodName);


        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.PROFORMA_INVOICE);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_PROFORMA_INVOICE_TABLE, languageId);

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");
        decimalFormat.setRoundingMode(RoundingMode.HALF_UP);
        currencyFormat.setRoundingMode(RoundingMode.HALF_UP);
        DecimalFormat percFormat = new DecimalFormat(" 0.##");
        percFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int rowNumber = 1;
        amount = BigDecimal.ZERO;
        amount = BigDecimal.ZERO;
        for (DealProduct dp : contract.getSale().getProducts()) {
            String html = htmlTemplate;

            Map<String, String> replacements = new HashMap<>();
            SolverHelper solverHelper = new SolverHelper(replacements);
            replacements.put("{product_proforma_invoice_number}", String.valueOf(rowNumber));

            if (dp.getProduct().getHsCode() != null && !dp.getProduct().getHsCode().isEmpty()) {
                replacements.put("{product_proforma_invoice_hs_code_label}", "HS CODE:");
            } else {
                replacements.put("{product_proforma_invoice_hs_code_label}", " ");
            }

            solverHelper.putValue("{product_proforma_invoice_hs_code}", dp.getProduct().getHsCode());

            if (dp.getProduct().getEuListOfWastes() != null && !dp.getProduct().getEuListOfWastes().isEmpty()) {
                replacements.put("{product_proforma_eu_list_label}", " - EC List No.:");
            } else {
                replacements.put("{product_proforma_eu_list_label}", " ");
            }

            solverHelper.putValue("{product_proforma_invoice_eu_list}", dp.getProduct().getEuListOfWastes());
            //solverHelper.putValue("{product_proforma_invoice_name}", dp.getProduct().getName());
            replacements.put("{dp_product_description}", dp.getDescription());

            if (dp.getDescription() != null && !dp.getDescription().isEmpty()) {
                replacements.put("{product_proforma_invoice_dp_description_label}", " - Description:");
            } else {
                replacements.put("{product_proforma_invoice_dp_description_label}", " ");
            }

            solverHelper.putValue("{product_proforma_invoice_description}", dp.getDescription());
            replacements.put("{product_proforma_invoice_price_description}", dp.getPriceDescription() != null && !dp.getPriceDescription().isEmpty() ? dp.getPriceDescription().concat("<br>") : "");
            if (dp.getPricingType() == PricingTypeEnum.CUSTOM) {
                replacements.put("{product_proforma_invoice_lme_perc}", "");
                replacements.put("{product_proforma_invoice_lme_price}", dp.getRate() != null ? currency + " " + currencyFormat.format(dp.getRate()) : "");
            } else {
                replacements.put("{product_proforma_invoice_lme_perc}", dp.getLmePricePercentage() != null ? percFormat.format(dp.getLmePricePercentage()).concat("%") : "");
                replacements.put("{product_proforma_invoice_lme_price}", dp.getLmePrice() != null ? currency + " " + currencyFormat.format(dp.getLmePrice()) : "");
            }

            replacements.put("{product_proforma_invoice_premium}", dp.getPremium() != null ? currencyFormat.format(dp.getPremium()) : "");
            //replacements.put("{product_proforma_invoice_quantity}", decimalFormat.format(dp.getQuantity()));
            replacements.put("{product_proforma_invoice_quantity}", decimalFormat.format(BigDecimal.valueOf(dp.getQuantity()).setScale(3, RoundingMode.HALF_UP)));
            replacements.put("{product_proforma_invoice_price}", currency + " " + currencyFormat.format(BigDecimal.valueOf(dp.getPrice()).setScale(2, RoundingMode.HALF_UP)));
            BigDecimal productAmount = BigDecimal.valueOf(dp.getQuantity()).multiply(BigDecimal.valueOf(dp.getPrice())).setScale(2, RoundingMode.HALF_UP);
            replacements.put("{product_proforma_invoice_amount}", currency + " " + currencyFormat.format(productAmount));

            for (Map.Entry<String, String> entry : replacements.entrySet()) {

                if (entry.getValue() == null) {
                    entry.setValue("");
                }

                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);

            rowNumber++;
            productAmount = BigDecimal.valueOf(dp.getQuantity()).multiply(BigDecimal.valueOf(dp.getPrice())).setScale(2, RoundingMode.HALF_UP);
            amount = amount.add(productAmount);

        }//for

        log.info("SUB TEMPLATE {} executada. String resultante: {}", methodName, builder.toString());

        return builder.toString();
    }
}