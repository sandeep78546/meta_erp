package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;
import uk.co.metaenterprices.api.domain.repository.PackingListRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PackinglistSolver implements Solver {

    private final Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final ContractRepository contractRepository;

    private final CountryRepository countryRepository;

    private final TemplateRepository templateRepository;

    private final PackingListRepository packingListRepository;

    private User user;

    private final UserService userService;

    private final ContractService contractService;

    private HttpServletRequest request;


    public PackinglistSolver(ContractRepository contractRepository,
                             CountryRepository countryRepository,
                             TemplateRepository templateRepository,
                             PackingListRepository packingListRepository,
                             UserService userService, ContractService contractService) {

        this.contractRepository = contractRepository;
        this.countryRepository = countryRepository;
        this.templateRepository = templateRepository;
        this.packingListRepository = packingListRepository;
        this.userService = userService;

        this.contractService = contractService;
    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long packingListId, Object... objects) throws Exception {

        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);

        LocalDateTime packingListDate = LocalDateTime.now();

        Contact saleContact = contract.getSale().getContact();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Country saleDestinationCountry = contract.getSale().getAddress().getCountry();
        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        PackingList packingList = packingListRepository.getReferenceById(packingListId);
        user = userService.findUserByToken(request);
        boolean salePaymentAccountIsNull = (contract.getSale().getPaymentAccount() == null);

        solverHelper.putValue("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}", saleMetaCompany.getName());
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

        replacements.put("{company_url_footer}", saleMetaCompany.getArchiveFooterId() != null ? String.valueOf(saleMetaCompany.getArchiveFooterId()) : "");
        replacements.put("{contract_code}", (contract.getOrderCode()));
        replacements.put("{contract_seller_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_city}", (saleDestinationAddress.getCity() != null) ? saleDestinationAddress.getCity() : "");
        replacements.put("{contract_seller_address_postal_code}", (saleDestinationAddress.getPostalCode() != null) ? saleDestinationAddress.getPostalCode() : "");
        replacements.put("{contract_seller_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");
        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_delivery_terms}", contract.getSale().getIncoterms() != null ? contract.getSale().getIncoterms() : "");
        //replacements.put("{contract_customer_purchase_order}", contract.getCustomerPurchaseOrder());
        replacements.put("{contract_country_of_delivery}", (contract.getSale().getAddress().getCountry() != null) ? (contract.getSale().getAddress().getCountry().getName()) : "");

        try {
            solverHelper.putValue("{UOM}", contract.getSale().getProducts().get(0).getProduct().getUOM());
        } catch (Exception e) {
            solverHelper.putValue("{UOM}", "");
        }

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            Country purchaseOriginCountry = contractService.getCountryOfOrigin(contract);
            replacements.put("{contract_country_of_origin}", (purchaseOriginCountry != null) ? (purchaseOriginCountry.getName()) : "");
        } else {
            for (DealProduct dp : contract.getSale().getProducts()) {
                if (dp.getAssociatedContractId() != null) {
                    Contract associatedContract = contractRepository.getReferenceById(dp.getAssociatedContractId());
                    Country purchaseOriginCountry = associatedContract.getPurchase().getAddress().getCountry();
                    replacements.put("{contract_country_of_origin}", (purchaseOriginCountry != null) ? (purchaseOriginCountry.getName()) : "");
                    break;
                }
            }
        }

        // replacements.put("{contract_sales_invoice_number}", contract.getSalesInvoiceNumber() != null ? contractService.generateDocumentNumber(contract.getSalesInvoiceNumber(), "INV") : "");
        replacements.put("{contract_sales_invoice_number}", packingList.getSinvNumber() != null ? packingList.getSinvNumber() : "");
        replacements.put("{contract_sales_invoice_date}", (contract.getSalesInvoiceDate() != null) ? contract.getSalesInvoiceDate().format(formatter) : "");
        replacements.put("{contract_sales_order}", (contract.getSalesOrder() != null) ? contract.getSalesOrder() : "");
        if (contract.getPaymentTerms() != null) {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentTerms() != null) ? contract.getSale().getPaymentTerms() : "");
        } else {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType().getDescription() != null) ? contract.getSale().getPaymentType().getDescription() : "");
        }
        replacements.put("{contact_code_meta}", (saleMetaCompany.getCode() != null) ? saleMetaCompany.getCode() : "");
        replacements.put("{packinglist_date}", packingListDate.format(formatter));

        replacements.put("[{packinglist:packinglist_products}]", subTemplatePackingList(contract, packingList));

        Map<String, String> totalizerResult = totalizer(packingList);
        replacements.put("{contract_seller_total_price}", totalizerResult.get("subtotal"));
        replacements.put("{commercial_invoice_tax}", totalizerResult.get("tax"));
        replacements.put("{packingList_total_of_packs}", totalizerResult.get("totalPacks"));
        replacements.put("{packingList_total_gross_weight}", totalizerResult.get("grossWeightTotal"));
        replacements.put("{packingList_total_net_weight}", totalizerResult.get("netWeightTotal"));

        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal vatRate = BigDecimal.valueOf(contract.getSale().getAddress().getCountry().getVat());
        tax = (vatRate.divide(BigDecimal.valueOf(100)));

        replacements.put("{country_of_delivery_vat_rate}", contract.getSale().getAddress().getCountry().getVat().toString());

        replacements.put("{contract_sales_company_bank_account_name}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getName()));
        replacements.put("{contract_sales_company_bank_account_number}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getAccountNumber()));
        replacements.put("{contract_sales_company_bank_account_sort_code}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSortCode()));
        replacements.put("{contract_sales_company_bank_account_iban}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getIban()));
        replacements.put("{contract_sales_company_bank_account_swift}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSwift()));

        //Valor do primeiro PACK do packing list
        replacements.put("{pack_container_number}", packingList.getPacks().get(0).getContainerNumber());
        replacements.put("{packinglist_bl_number}", packingList.getBillOfLandingNumber());

        replacements.put("{company_manager_name}", user.getName());
        replacements.put("{company_manager_stamp_signature}",  user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()) : "");
        replacements.put("{company_occupation}", user.getOccupation());
        replacements.put("{company_email}", user.getUsername());

        replacements.put("{user_signature}", user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()) : "");
        replacements.put("{company_stamp}", saleMetaCompany.getArchiveStampId() != null ? String.valueOf(saleMetaCompany.getArchiveStampId()) : "");

        replacements.put("{packinglist_package_type}", packageTypeSelector(packingList));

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

    public String subTemplatePackingList(Contract contract, PackingList packingList) throws Exception {

        String methodName = new Object() {
        }
                .getClass()
                .getEnclosingMethod()
                .getName();

        log.info("Executing SUB TEMPLATE {} ", methodName);

        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.PACKING_LIST);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_PACKINGLIST_TABLE,languageId);

        DecimalFormat currencyFormat = new DecimalFormat(contract.getCurrency() + " 0.00");
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int counter = 0;

        for (Pack p : packingList.getPacks()) {

            counter++;

            String html = htmlTemplate;

            Map<String, String> replacements = new HashMap<>();
            //replacements.put("{packinglist_packs_counter}", String.valueOf(counter));
            replacements.put("{row_number}", String.valueOf(counter));

            for (DealProduct dp : contract.getSale().getProducts()) {
                if (Objects.equals(p.getProduct().getId(), dp.getProduct().getId())) {

                    var lmepricepercentage = 0f;

                    if (dp.getLmePricePercentage() != null) {
                        lmepricepercentage = dp.getLmePricePercentage();
                    }

                    replacements.put("{pack_product_hs_code}", ((p.getDealProduct().getProduct().getHsCode() != null) ? (p.getDealProduct().getProduct().getHsCode()) : ""));
                    replacements.put("{pack_container_number}", ((p.getContainerNumber() != null) ? (p.getContainerNumber()) : ""));
                    replacements.put("{dp_product_description}", dp.getDescription() != null && !dp.getDescription().isEmpty() ? dp.getDescription() : " ");
                    replacements.put("{pack_product_gross_weight}", p.getGrossWeight() != null ? decimalFormat.format(p.getGrossWeight()) : "");
                    replacements.put("{pack_product_net_weight}", p.getNetWeight() != null ? decimalFormat.format(p.getNetWeight()) : "");
                    //replacements.put("{contract_product_lme_price}", currencyFormat.format(dp.getLmePrice()));
                    replacements.put("{product_contract_lme_percentual}", decimalFormat.format(lmepricepercentage));
                    replacements.put("{pack_product_quantity}", p.getQtyPacking().toString());
                    replacements.put("{pack_type}", p.getPackingType());
                    float uPrice = (lmepricepercentage * dp.getRate().floatValue());
                    replacements.put("{product_contract_uprice}", currencyFormat.format(uPrice));
                    float total = uPrice * p.getNetWeight().floatValue();
                    replacements.put("{product_contract_total}", currencyFormat.format(total));

                }//if
            }//for

            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);
        }//for


        log.info("SUB TEMPLATE {} executed. String output: {}", methodName, builder.toString());

        return builder.toString();
    }

    public Map<String, String> totalizer(PackingList packingList) {

        Map<String, String> result = new HashMap<>();
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        DecimalFormat currencyFormat = new DecimalFormat(packingList.getContract().getCurrency() + " 0.00");
        BigDecimal generalTotal = BigDecimal.ZERO;
        Double grossWeightTotal = 0D;
        Double netWeightTotal = 0D;
        int totalPacks = 0;

        Map<DealProduct, BigDecimal> productPrices = new HashMap<>();

        for (DealProduct dp : contract.getSale().getProducts()) {
            productPrices.put(dp, BigDecimal.valueOf(dp.getRate()));
        }

        for (Pack p : packingList.getPacks()) {

            BigDecimal productPrice = productPrices.get(p.getDealProduct());

            if (productPrice != null) {
                BigDecimal packTotal = productPrice.multiply(BigDecimal.valueOf(p.getNetWeight()));
                generalTotal = generalTotal.add(packTotal);
            }

            grossWeightTotal += p.getGrossWeight();
            netWeightTotal += p.getNetWeight();
            totalPacks += p.getQtyPacking();

        }

        float vatRate = contract.getSale().getAddress().getCountry().getVat() / 100;
        float tax = vatRate * generalTotal.floatValue();

        result.put("subtotal", String.format("%s", currencyFormat.format(generalTotal)));
        result.put("totalPacks", String.valueOf(totalPacks));
        result.put("grossWeightTotal", decimalFormat.format(grossWeightTotal));
        result.put("netWeightTotal", decimalFormat.format(netWeightTotal));
        result.put("tax", Float.toString(tax));

        return result;
    }


    private String packageTypeSelector(PackingList packingList) {
        Set<String> packageTypes = new HashSet<>();
        for (Pack p : packingList.getPacks()) {
            packageTypes.add(p.getPackingType());
        }
        return packageTypes.size() == 1 ? packageTypes.iterator().next() : "PACKAGES";
    }


}
