package uk.co.metaenterprices.api.application.keysolver;

import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.PricingTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;
import uk.co.metaenterprices.api.domain.repository.PackingListRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class CommercialInvoiceSolver implements Solver {

    private Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final CountryRepository countryRepository;

    private final TemplateRepository templateRepository;

    private final PackingListRepository packingListRepository;

    private final ContractService contractService;

    private final ContractRepository contractRepository;

    private List<Pack> packsByProduct = new ArrayList<>();

    public CommercialInvoiceSolver(CountryRepository countryRepository,
                                   TemplateRepository templateRepository,
                                   PackingListRepository packingListRepository,
                                   ContractService contractService,
                                   ContractRepository contractRepository) {

        this.countryRepository = countryRepository;
        this.templateRepository = templateRepository;
        this.packingListRepository = packingListRepository;
        this.contractService = contractService;
        this.contractRepository = contractRepository;
    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long packingListId, Object... objects) throws Exception {

        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");
        DecimalFormat percFormat = new DecimalFormat( " 0.##");
        percFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        Country countryOfOrigin = contractService.getCountryOfOrigin(contract);

        Contact saleContact = contract.getSale().getContact();
        Address saleOriginAddress = contract.getSale().getAddress();
        Country saleOriginCountry = contract.getSale().getAddress().getCountry();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        PackingList packingList = packingListRepository.getReferenceById(packingListId);
        boolean salePaymentAccountIsNull  = (contract.getSale().getPaymentAccount() == null);

        solverHelper.putValue("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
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

        replacements.put("{contract_seller_contact_id}", saleContact.getId().toString());
        solverHelper.putValue("{contract_seller_external_order_number}", contract.getSale().getExternalOrderNumber());
        solverHelper.putValue("{contract_mode_of_transport}", contract.getModeOfTransport());
        replacements.put("{contract_sales_offer_code}", (contract.getSale().getOffer() != null) ? contract.getSale().getOffer().getOrderCode() : "");

        replacements.put("{company_url_footer}", String.valueOf(saleMetaCompany.getArchiveFooterId()));
        replacements.put("{contract_seller_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", evaluate(saleDestinationAddress.getAddressLine1()));
        replacements.put("{contract_seller_address_line2}", evaluate(saleDestinationAddress.getAddressLine2()));
        replacements.put("{contract_seller_address_city}", (saleDestinationAddress.getCity() != null) ? saleOriginAddress.getCity() : "");
        replacements.put("{contract_seller_address_state}", evaluate(saleDestinationAddress.getState()));
        replacements.put("{contract_seller_address_postal_code}", (saleDestinationAddress.getPostalCode() != null) ? saleOriginAddress.getPostalCode() : "");
        replacements.put("{contract_seller_address_country}", (saleOriginCountry.getName() != null) ? saleOriginCountry.getName() : "");
        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_delivery_terms}", evaluate(contract.getSale().getIncoterms()));
        replacements.put("{contract_customer_purchase_order}", contract.getCustomerPurchaseOrder());
        replacements.put("{contract_country_of_delivery}", evaluate(saleDestinationAddress.getCountry().getName()));
        replacements.put("{contract_country_of_origin}", evaluate(countryOfOrigin.getName()));
        replacements.put("{contract_sales_invoice_number}", packingList.getSinvNumber());
        //replacements.put("{contract_sales_invoice_date}", (contract.getSalesInvoiceDate() != null) ? contract.getSalesInvoiceDate().format(formatter) : "");
        LocalDateTime now = LocalDateTime.now();
        replacements.put("{contract_sales_invoice_date}", now.format(formatter));
        replacements.put("{contract_sales_order}", (contract.getSalesOrder() != null) ? contract.getSalesOrder() : "");
        replacements.put("{packinglist_bl_number}", (packingList.getBillOfLandingNumber() != null) ? packingList.getBillOfLandingNumber() : "");
        replacements.put("{contract_code}", contract.getOrderCode());
        solverHelper.putValue("{contract_port_loading}", contract.getPortOfLoading());
        solverHelper.putValue("{contract_port_delivery}", contract.getPortOfDelivery());
        solverHelper.putValue("{contract_sales_notes}", contract.getSale().getNotes());

        if (contract.getSale().getPaymentTerms() != null && contract.getSale().getPaymentType() != null) {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType() != null) ? contract.getSale().getPaymentType().getDescription() + " " + contract.getSale().getPaymentTerms(): "");
        } else {
            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType().getDescription() != null) ? contract.getSale().getPaymentType().getDescription() : "");
        }

//        if (contract.getPaymentTerms() != null) {
//            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentTerms() != null) ? contract.getSale().getPaymentTerms() : "");
//        } else {
//            replacements.put("{contract_payment_terms}", (contract.getSale().getPaymentType().getDescription() != null) ? contract.getSale().getPaymentType().getDescription() : "");
//        }

        replacements.put("[{commercial_invoice:contract_seller_products}]", subTemplateCommercialInvoice(contract, packingList));

        Map<String, String> totalizerResult = totalizer(contract, packsByProduct);
        replacements.put("{contract_seller_total_price}", totalizerResult.get("subtotal"));
        replacements.put("{commercial_invoice_tax}", totalizerResult.get("tax"));
        replacements.put("{commercial_invoice_total_with_tax}", totalizerResult.get("total"));

        // TODO Rever VAT

        BigDecimal tax = BigDecimal.ZERO;
        BigDecimal vatRate = BigDecimal.valueOf(saleDestinationAddress.getCountry().getVat());
        tax = (vatRate.divide(BigDecimal.valueOf(100))) ;

        replacements.put("{country_of_delivery_vat_rate}", percFormat.format(contract.getSale().getAddress().getCountry().getVat()) + "%");

        replacements.put("{contract_sales_company_bank_account_name}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getName()));
        replacements.put("{contract_sales_company_bank_account_number}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getAccountNumber()));
        replacements.put("{contract_sales_company_bank_account_sort_code}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSortCode()));
        replacements.put("{contract_sales_company_bank_account_iban}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getIban()));
        replacements.put("{contract_sales_company_bank_account_swift}", (salePaymentAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSwift()));

        //Valor do primeiro PACK do packing list
        Set<String> containersList = new HashSet<>();
        for(Pack p:packingList.getPacks()){
            containersList.add(p.getContainerNumber());
        }
        String containers = containersList.stream().collect(Collectors.joining(" / "));
        replacements.put("{pack_container_number}", containers);

        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    private void castObjects(Object... objects) {
        for (Object o: objects) {
            if (o instanceof Contract) {
                this.contract = (Contract) o;
            }//if
        }//for
    }


    public String subTemplateCommercialInvoice(Contract contract, PackingList packingList) throws Exception {
        String methodName = new Object() {}
                .getClass()
                .getEnclosingMethod()
                .getName();

        log.info("Executing SUB TEMPLATE {} ", methodName);

        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.COMMERCIAL_INVOICE);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_COMMERCIAL_INVOICE_TABLE,languageId);

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        DecimalFormat decimalFormat = new DecimalFormat("#,##0.000");
        DecimalFormat percFormat = new DecimalFormat( " 0.##");
        percFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int counter = 0;

        packsByProduct = groupPacksByProduct(packingList.getPacks());

        for (Pack p : packsByProduct) {
            counter++;

            String html = htmlTemplate;

            Map<String, String> replacements = new HashMap<>();
            replacements.put("{commercial_invoice_packs_counter}", String.valueOf(counter));

            SolverHelper solverHelper = new SolverHelper(replacements);

            for (DealProduct dp : contract.getSale().getProducts()) {
                if (Objects.equals(p.getDealProduct().getId(), dp.getId())) {

                    /*solverHelper.putValue("{pack_product_hs_code}", dp.getProduct().getHsCode());
                    if(dp.getProduct().getEuListOfWastes() != null && !dp.getProduct().getEuListOfWastes().isEmpty()){
                        replacements.put("{pack_product_eu_list_label}"," - EC List No.:");
                    } else {
                        replacements.put("{pack_product_eu_list_label}"," ");
                    }
                    solverHelper.putValue("{pack_product_eu_list}", dp.getProduct().getEuListOfWastes());
                    solverHelper.putValue("{pack_product_description}", dp.getProduct().getName());
                    replacements.put("{pack_product_price_description}", dp.getPriceDescription() != null && !dp.getPriceDescription().isEmpty() ? dp.getPriceDescription().concat("<br>"):"");*/
                    replacements.put("{dp_product_description}", dp.getDescription() != null && !dp.getDescription().isEmpty() ? dp.getDescription() : "");

                    if(dp.getPricingType() == PricingTypeEnum.CUSTOM) {
                        replacements.put("{product_contract_lme_percentual}", "");
                        replacements.put("{contract_product_lme_price}", dp.getRate() != null ? currency + " " + currencyFormat.format(dp.getRate()) : "");
                    } else {
                        replacements.put("{product_contract_lme_percentual}", dp.getLmePricePercentage() != null ? percFormat.format(dp.getLmePricePercentage()).concat("%") : "");
                        replacements.put("{contract_product_lme_price}", dp.getLmePrice() != null ? currency + " " + currencyFormat.format(dp.getLmePrice()) : "");
                    }

                    replacements.put("{pack_product_quantity}", decimalFormat.format(p.getNetWeight()));

                    // Calculando preço unitário
                    BigDecimal uPrice = BigDecimal.valueOf(dp.getPrice());
                    replacements.put("{product_contract_uprice}", currency + " " + currencyFormat.format(uPrice));

                    // Calculando total
                    BigDecimal total = uPrice.multiply(BigDecimal.valueOf(p.getNetWeight()))
                            .setScale(2, RoundingMode.HALF_UP);
                    replacements.put("{product_contract_total}", currency + " " + currencyFormat.format(total));
                    replacements.put("{product_contract_premium}", dp.getPremium() != null ? currencyFormat.format(dp.getPremium()) : "");
                }
            }

            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);
        }

        log.info("SUB TEMPLATE {} executed. String output: {}", methodName, builder.toString());

        return builder.toString();
    }



/*    public String totalizer(PackingList packingList) {
        DecimalFormat currencyFormat = new DecimalFormat(packingList.getContract().getCurrency() + " 0.##");
        BigDecimal generalTotal = BigDecimal.ZERO;

        Map<Product, BigDecimal> productPrices = new HashMap<>();

        //var contract = contractRepository.getReferenceById(packingList.getContract().getId());

        for (ProductContract pc : contract.getSellerContract().getProductContracts()) {
            productPrices.put(pc.getProduct(), BigDecimal.valueOf(pc.getRate()));
        }

        for (Pack p : packingList.getPacks()) {

            BigDecimal productPrice = productPrices.get(p.getProduct());

            if (productPrice != null) {
                BigDecimal packTotal = productPrice.multiply(BigDecimal.valueOf(p.getNetWeight()));
                generalTotal = generalTotal.add(packTotal);
            }
        }

        return String.format("%s", currencyFormat.format(generalTotal));
    }*/

    public Map<String, String> totalizer(Contract contract, List<Pack> packs) {
        Map<String, String> result = new HashMap<>();
        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();
        BigDecimal generalTotal = BigDecimal.ZERO;
        Map<DealProduct, BigDecimal> productPrices = new HashMap<>();

        for (DealProduct dp : contract.getSale().getProducts()) {
            productPrices.put(dp, BigDecimal.valueOf(dp.getPrice()));
        }

        for (Pack p : packs) {
            BigDecimal productPrice = productPrices.get(p.getDealProduct());
            if (productPrice != null) {
                BigDecimal netWeight = BigDecimal.valueOf(p.getNetWeight());
                BigDecimal packTotal = productPrice.multiply(netWeight).setScale(2, RoundingMode.HALF_UP);
                generalTotal = generalTotal.add(packTotal);
            }
        }

        BigDecimal vatRate = BigDecimal.valueOf(contract.getSale().getAddress().getCountry().getVat());
        BigDecimal tax = generalTotal.multiply(vatRate.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP))
                .setScale(2, RoundingMode.HALF_UP);

        result.put("subtotal", formatCurrency(generalTotal, currency));
        result.put("tax", formatCurrency(tax, currency));
        result.put("total", formatCurrency(generalTotal.add(tax), currency));

        return result;
    }

    private String formatCurrency(BigDecimal value, String currency) {
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        return currency + " " + currencyFormat.format(value);
    }

    public List<Pack> groupPacksByProduct(List<Pack> packs) {
        return packs.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(Pack::getDealProduct))
                .entrySet()
                .stream()
                .map(entry -> {
                    DealProduct product = entry.getKey();
                    List<Pack> packGroup = entry.getValue();

                    Pack aggregatedPack = new Pack();
                    aggregatedPack.setDealProduct(product);
                    aggregatedPack.setGrossWeight(packGroup.stream().map(Pack::getGrossWeight).filter(Objects::nonNull).reduce(0.0, Double::sum));
                    aggregatedPack.setNetWeight(packGroup.stream().map(Pack::getNetWeight).filter(Objects::nonNull).reduce(0.0, Double::sum));
                    aggregatedPack.setQuantityReceived(packGroup.stream().map(Pack::getQuantityReceived).filter(Objects::nonNull).reduce(0.0, Double::sum));

                    return aggregatedPack;
                })
                .collect(Collectors.toList());
    }

}