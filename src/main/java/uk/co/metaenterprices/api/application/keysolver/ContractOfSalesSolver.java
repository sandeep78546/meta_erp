package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class ContractOfSalesSolver implements Solver {

    private Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private User user;

    private HttpServletRequest request;

    private final ContactRepository contactRepository;

    private final AddressRepository addressRepository;

    private final ContractRepository contractRepository;

    private final CountryRepository countryRepository;

    private final CompanyRepository companyRepository;

    private final TemplateRepository templateRepository;

    private final ContractService contractService;

    private final UserService userService;

    private double amount = 0;

    private Set<String> productCodes = new HashSet<>();


    public ContractOfSalesSolver(ContactRepository contactRepository,
                                 AddressRepository addressRepository,
                                 ContractRepository contractRepository, CountryRepository countryRepository,
                                 CompanyRepository companyRepository,
                                 TemplateRepository templateRepository, ContractService contractService,
                                 UserService userService) {

        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.contractRepository = contractRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.templateRepository = templateRepository;
        this.contractService = contractService;
        this.userService = userService;

    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);

        SolverHelper solverHelper = new SolverHelper(replacements);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        LocalDateTime now = LocalDateTime.now();


        Contact buyer = contract.getSale().getContact();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Country saleDestinationCountry = contract.getSale().getAddress().getCountry();


        Country countryOfOrigin = contractService.getCountryOfOrigin(contract);
        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country saleCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        user = userService.findUserByToken(request);
        boolean salePaymentAccountIsNull = (contract.getSale().getPaymentAccount() == null);

        solverHelper.putValue("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
        solverHelper.putValue("{company_url_footer}", String.valueOf(saleMetaCompany.getArchiveFooterId()));
        solverHelper.putValue("{company_stamp}", String.valueOf(saleMetaCompany.getArchiveStampId()));
        solverHelper.putValue("{meta_company_email}", saleMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", saleMetaCompany.getWebSite());

        solverHelper.putValue("{meta_company_name}",saleMetaCompany.getName());
        solverHelper.putValue("{meta_company_number}", saleMetaCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", saleMetaCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", saleMetaCompany.getAddress().getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", saleMetaCompany.getAddress().getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", saleMetaCompany.getAddress().getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", saleMetaCompany.getAddress().getCity());
        solverHelper.putValue("{meta_company_address_state}", saleMetaCompany.getAddress().getState());
        solverHelper.putValue("{meta_company_country}", saleMetaCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", saleMetaCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", saleMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", saleMetaCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", saleMetaCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", saleMetaCompany.getEoriNumber());

        // replacements.put("{user_signature}", (user.getSignatureFile() != null ? user.getSignatureFile() : ""));
        replacements.put("{user_signature}", (user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()) : ""));


        replacements.put("{contract_sales_invoice_date}", contract.getSalesInvoiceDate().format(formatter));
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");

        replacements.put("{offer_code}", (contract.getSale().getOffer() != null) ? contract.getSale().getOffer().getOrderCode() : " ");

        replacements.put("{buyer_name}", (buyer.getName() != null) ? buyer.getName() : "");
        replacements.put("{buyer_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{buyer_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{buyer_address_city}", (saleDestinationAddress.getCity() != null) ? saleDestinationAddress.getCity() : "");
        replacements.put("{buyer_address_postal_code}", (saleDestinationAddress.getPostalCode() != null) ? saleDestinationAddress.getPostalCode() : "");
        replacements.put("{buyer_address_state}", (saleDestinationAddress.getState() != null) ? saleDestinationAddress.getState() : "");
        replacements.put("{buyer_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");
        replacements.put("{country_of_origin}", (countryOfOrigin.getName() != null) ? countryOfOrigin.getName() : "");

        replacements.put("{buyer_vat}", (buyer.getVat() != null) ? buyer.getVat() : "");

        replacements.put("{contract_delivery_terms}", contract.getSale().getIncoterms() != null ? contract.getSale().getIncoterms() : "");

        String termsOfPayment = (contract.getSale().getPaymentType() != null ? contract.getSale().getPaymentType().getDescription() : "");
        termsOfPayment = termsOfPayment + " " + (contract.getSale().getPaymentTerms() != null ? contract.getSale().getPaymentTerms() : "");
        replacements.put("{contract_terms_of_payment}", termsOfPayment);

/*        if (contract.getPurchase().getPaymentTerms() != null) {
            replacements.put("{contract_buyer_payment_terms}", (contract.getPurchase().getPaymentTerms() != null) ? contract.getPurchase().getPaymentTerms() : "");
        } else {
            replacements.put("{contract_buyer_payment_terms}", (contract.getPurchase().getPaymentType().getDescription() != null) ? contract.getPurchase().getPaymentType().getDescription() : "");
        }*/

/*        String buyerPaymentTerms = getBuyerPaymentTerms(contract);
        if (buyerPaymentTerms != null) {
            replacements.put("{contract_buyer_payment_terms}", buyerPaymentTerms);
        } else {
            replacements.put("{contract_buyer_payment_terms}", (contract.getPurchase().getPaymentTerms() != null) ? contract.getPurchase().getPaymentTerms() : (contract.getPurchase().getPaymentType().getDescription() != null) ? contract.getPurchase().getPaymentType().getDescription() : "");
        }*/

        replacements.put("{contract_buyer_payment_terms}", (contract.getSale().getPaymentTerms() == null ? "" : contract.getSale().getPaymentTerms()));
        replacements.put("{contract_sales_company_bank_account_name}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getName()));
        replacements.put("{contract_sales_company_bank_account_number}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getAccountNumber()));
        replacements.put("{contract_sales_company_bank_account_sort_code}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSortCode()));
        replacements.put("{contract_sales_company_bank_account_iban}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getIban()));
        replacements.put("{contract_sales_company_bank_account_swift}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSwift()));

        replacements.put("[{contract_of_sales:subject_of_the_contract_of_sales}]", subTemplateSubjectContractOfSales(contract));
        replacements.put("{subject_contract_of_sales_total}", currency + " " + currencyFormat.format(amount));

        replacements.put("{contract_products_codes}", new ArrayList<>(productCodes).toString());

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

    private String getBuyerPaymentTerms(Contract contract) {
        if (contract.getType().equals(ContractTypeEnum.SELL) || contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            if (!contract.getAssociationStatus().equals(AssociationStatusEnum.PENDING) && !contract.getAssociationStatus().equals(AssociationStatusEnum.NOT_APPLY)) {
                Long associatedContractId = contract.getSale().getProducts().get(0).getAssociatedContractId();
                Contract associatedContract = contractRepository.findById(associatedContractId).orElse(null);
                if (associatedContract != null) {
                    if (associatedContract.getPurchase().getPaymentTerms() != null) {
                        return associatedContract.getPurchase().getPaymentTerms();
                    } else if (associatedContract.getPurchase().getPaymentType().getDescription() != null) {
                        return associatedContract.getPurchase().getPaymentType().getDescription();
                    }
                }
            }
        }
        return null;
    }



    public String subTemplateSubjectContractOfSales(Contract contract) throws Exception {
        String methodName = new Object() {
        }
                .getClass()
                .getEnclosingMethod()
                .getName();

        log.info("Executando SUB TEMPLATE {} ", methodName);


        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.CONTRACT_OF_SALES);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.SUBJECT_CONTRACT_OF_SALES,languageId);

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int rowNumber = 1;
        amount = 0.00;

        for (DealProduct dp : contract.getSale().getProducts()) {
            String html = htmlTemplate;

            Map<String, String> replacements = new HashMap<>();
            replacements.put("{subject_contract_of_sales_number}", String.valueOf(rowNumber));
            replacements.put("{subject_contract_of_sales_code}", "HS Code: \n" + (dp.getProduct().getHsCode() != null ? dp.getProduct().getHsCode() : "") + "\nMaterial code: \n" + (dp.getProduct().getEuListOfWastes() != null ? dp.getProduct().getEuListOfWastes() : ""));
            //replacements.put("{subject_contract_of_sales_product_description}", dp.getProduct().getName() + " " + (dp.getPriceDescription() != null ? dp.getPriceDescription() : ""));
            replacements.put("{dp_product_description}", dp.getDescription() != null && !dp.getDescription().isEmpty() ? dp.getDescription() : " ");
            replacements.put("{subject_contract_of_sales_price}", currency + " " + currencyFormat.format(dp.getPrice()));
            replacements.put("{subject_contract_of_sales_premium}", currency + " " + currencyFormat.format(dp.getPremium()));
            replacements.put("{subject_contract_of_sales_uprice}", currency + " " + currencyFormat.format(dp.getPrice()));
            replacements.put("{subject_contract_of_sales_quantity}", decimalFormat.format(dp.getQuantity()));


            replacements.put("{subject_contract_of_sales_amount}", currency + " " + currencyFormat.format(dp.getQuantity() * dp.getPrice()));

            for (Map.Entry<String, String> entry : replacements.entrySet()) {

                if (entry.getValue() == null) {
                    entry.setValue("");
                }

                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);

            rowNumber++;
            amount = amount + (dp.getQuantity() * dp.getPrice());
            productCodes.add(dp.getProduct().getCode());

        }//for

        log.info("SUB TEMPLATE {} executada. String resultante: {}", methodName, builder.toString());

        return builder.toString();
    }

}


