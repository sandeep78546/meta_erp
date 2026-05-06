package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.NoteProductDetail;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


@Service
public class CreditNoteSolver implements Solver {
    
    private Map<String, String> replacements = new HashMap<>();
    
    private Contract contract;
    
    private User user;
    
    private HttpServletRequest request;
    
    private final ContactRepository contactRepository;
    
    private final AddressRepository addressRepository;
    
    private final CountryRepository countryRepository;
    
    private final CompanyRepository companyRepository;

    private final ContractService contractService;

    private final ContractRepository contractRepository;
    
    private final TemplateRepository templateRepository;
    
    private final UserService userService;
    
    private double amount = 0;
    
    List<NoteProductDetail> noteProducts = new ArrayList<>();
    


    public CreditNoteSolver(ContactRepository contactRepository,
                                    AddressRepository addressRepository,
                                    CountryRepository countryRepository,
                                    CompanyRepository companyRepository,
                                    ContractService contractService,
                                    ContractRepository contractRepository,
                                    TemplateRepository templateRepository,
                                    UserService userService) {
        
        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.contractService = contractService;
        this.contractRepository = contractRepository;
        this.templateRepository = templateRepository;
        this.userService = userService;
        
    }

    
    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
        
        castObjects(objects);

        LocalDateTime now = LocalDateTime.now();

        DecimalFormat decimalFormat = new DecimalFormat("0.00");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        SolverHelper solverHelper = new SolverHelper(replacements);

        Contact saleContact = contract.getSale().getContact();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Country saleDestinationCountry = contract.getSale().getAddress().getCountry();
        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        boolean salesCompanyBankAccountIsNull  = (contract.getSale().getPaymentAccount() == null);
        user = userService.findUserByToken(request);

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
        solverHelper.putValue("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
        solverHelper.putValue("{company_url_footer}", String.valueOf(saleMetaCompany.getArchiveFooterId()));
        solverHelper.putValue("{company_stamp}", String.valueOf(saleMetaCompany.getArchiveStampId()));
        solverHelper.putValue("{meta_company_email}", saleMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", saleMetaCompany.getWebSite());
        solverHelper.putValue("{meta_company_eori}", saleMetaCompany.getEoriNumber());


        replacements.put("{buyer_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{buyer_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{buyer_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{buyer_address_city}", (saleDestinationAddress.getCity() != null) ? saleDestinationAddress.getCity() : "");
        replacements.put("{buyer_address_postal_code}", (saleDestinationAddress.getPostalCode() != null) ? saleDestinationAddress.getPostalCode() : "");
        replacements.put("{buyer_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");

        String regex = "(\\d+-\\d+)";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(contract.getCommercialInvoiceNumberFormatted());
        if (matcher.find()) {
            String cn_code = "CN"+matcher.group(1);
            replacements.put("{credit_note_number}", cn_code);
        } else {
            replacements.put("{credit_note_number}", "");
        }

        replacements.put("{sales_invoice_number}", contract.getCommercialInvoiceNumberFormatted());

        replacements.put("{current_date}", now.format(formatter));

//        replacements.put("{company_url_logo}", saleMetaCompany.getLogoFile());
//        replacements.put("{company_url_footer}", saleMetaCompany.getFooterFile());
//
        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");
        
        replacements.put("{contract_seller_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");

        noteProducts = getNoteProducts(contract);

        BigDecimal vatRate = BigDecimal.valueOf(saleDestinationAddress.getCountry().getVat());
        BigDecimal dealProductsTotal = getTotalAmountOfDealProducts();

        BigDecimal vatAmount = dealProductsTotal.multiply(vatRate).divide(BigDecimal.valueOf(100));

        BigDecimal generalTotal = dealProductsTotal.add(vatAmount);
        
        replacements.put("{contract_total_vat}", currency + " " + currencyFormat.format(vatAmount));

        replacements.put("{country_of_delivery_vat_rate}", decimalFormat.format(contract.getSale().getAddress().getCountry().getVat()));

        replacements.put("{country_of_origin}", contractService.getCountryOfOrigin(contract).getName());

        replacements.put("[{credit_note:product_of_the_credit_note}]", subTemplateCreditNote(contract));

        replacements.put("{product_credit_note_total}", currency + " " + currencyFormat.format(dealProductsTotal));
        replacements.put("{product_credit_note_general_total}", currency + " " + currencyFormat.format(generalTotal));

        /*replacements.put("{contract_sales_company_bank_account_name}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getName()));
        replacements.put("{contract_sales_company_bank_account_number}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getAccountNumber()));
        replacements.put("{contract_sales_company_bank_account_sort_code}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSortCode()));
        replacements.put("{contract_sales_company_bank_account_iban}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getIban()));
        replacements.put("{contract_sales_company_bank_account_swift}", (salesCompanyBankAccountIsNull ? "" : contract.getSale().getPaymentAccount().getSwift()));*/
        
        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }
    
    private void castObjects(Object... objects) {
        for (Object o: objects) {
            if (o instanceof Contract) {
                this.contract = (Contract) o;
            }//if
            if (o instanceof HttpServletRequest) {
                this.request = (HttpServletRequest) o;
            }//if
        }//for
    }

    
    public String subTemplateCreditNote(Contract contract) throws Exception {
        String methodName = new Object() {}
                    .getClass()
                    .getEnclosingMethod()
                    .getName();

        log.info("Executing SUB TEMPLATE {} ", methodName);

        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.CREDIT_NOTE);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_CREDIT_NOTE,languageId);

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        DecimalFormat quantityFormat = new DecimalFormat("#,##0.000");
        quantityFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int rowNumber = 1;
        amount = 0.00;
        
        Double resultQuantity = 0.0;
        
        for (NoteProductDetail npd: noteProducts) {
            String html = htmlTemplate;
            DealProduct dp = npd.dp();

            resultQuantity = npd.quantity();

            Map<String, String> replacements = new HashMap<>();
            replacements.put("{product_credit_note_number}", String.valueOf(rowNumber));
            replacements.put("{product_credit_note_code}", String.valueOf(dp.getProduct().getCode()));
            replacements.put("{product_credit_note_description}", dp.getProduct().getName() + (dp.getProduct().getHsCode() != null ? "\n - HS CODE: " + dp.getProduct().getHsCode() : ""));
            replacements.put("{product_credit_note_lme_price}", dp.getLmePrice() != null ? String.valueOf(dp.getLmePrice()) : "");
            replacements.put("{product_credit_note_lme_price_percentage}", dp.getLmePricePercentage() != null ? String.valueOf(dp.getLmePricePercentage()) : "");
            replacements.put("{product_credit_note_premium}", dp.getPremium() != null ? String.valueOf(dp.getPremium()) : "");
            replacements.put("{product_credit_note_quantity}", quantityFormat.format(resultQuantity));
            replacements.put("{product_credit_note_price}", currency + " " + currencyFormat.format(dp.getPrice()));
            replacements.put("{product_credit_note_amount}", currency + " " + currencyFormat.format(resultQuantity * dp.getPrice()));

            for (Map.Entry<String, String> entry : replacements.entrySet()) {

                if (entry.getValue() == null) {
                    entry.setValue("");
                }

                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }
            
            builder.append(html);
            
            rowNumber++;
            amount = amount + (resultQuantity * dp.getPrice());
            
        }//for

        log.info("SUB TEMPLATE {} executed. String output: {}", methodName, builder.toString());
        
        return builder.toString();
    }

    public BigDecimal getTotalAmountOfDealProducts() {
        BigDecimal totalAmount = BigDecimal.ZERO;

        for (NoteProductDetail np: noteProducts) {
            totalAmount = totalAmount.add(BigDecimal.valueOf(np.quantity() * np.dp().getPrice()));
        }
        
        return totalAmount;
    }

    public List<NoteProductDetail> getNoteProducts(Contract contract) throws Exception {
        log.info("Selecting products to be listed in the Credit Note");
        List<NoteProductDetail> products = new ArrayList<>();

        if (contract.getWeightTolerance() == null) {
            throw new IllegalStateException("Contract weight tolerance is not defined. Please check the contract details and ensure 'weightTolerance' is set.");
        }

        List<Container> containers = contract.getContainersSummary();

        for (Container container : containers) {
            Double quantityReceived = container.getQuantityReceived();
            Double netWeight = container.getNetWeight();

            if (quantityReceived != null && netWeight != null) {
                BigDecimal received = BigDecimal.valueOf(quantityReceived).setScale(3, RoundingMode.HALF_UP);
                BigDecimal weight = BigDecimal.valueOf(netWeight).setScale(3, RoundingMode.HALF_UP);
                BigDecimal difference = weight.subtract(received).abs();
                BigDecimal tolerance = BigDecimal.valueOf(contract.getWeightTolerance()).setScale(3, RoundingMode.HALF_UP);

                boolean exceedsTolerance = difference.compareTo(tolerance) > 0;

                if ( (received.compareTo(weight) < 0) && exceedsTolerance) {
                    NoteProductDetail detail = new NoteProductDetail(container.getDealProduct(), difference.doubleValue());
                    products.add(detail);
                }
            }
        }

        log.info("{} products found to be listed in the Credit Note", products.size());
        return products;
    }

    private DealProduct selectLowerPriceDealProduct(Contract contract, Long productId) throws Exception {
        log.info("Looking for Product with ID {} and with the lowest price", productId);
        return contract.getSale().getProducts().stream()
                .filter(dp -> dp.getProduct().getId().equals(productId))
                .min(Comparator.comparingDouble(DealProduct::getPrice))
                .orElseThrow(() -> new NoSuchElementException("Product not found. ID: " + productId));
    }

}


