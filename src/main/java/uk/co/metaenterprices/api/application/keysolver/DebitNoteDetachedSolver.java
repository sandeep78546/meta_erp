package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import lombok.Getter;
import lombok.Setter;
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
public class DebitNoteDetachedSolver implements Solver {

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

    private final DealProductRepository dealProductRepository;

    private final CreditDebitTypeRepository creditDebitTypeRepository;

    private final UserService userService;

    private final DetachedNoteRepository detachedNoteRepository;

    private double amount = 0;

    private String notes = "";


    @Getter @Setter
    private DetachedNote note;

    List<NoteProductDetail> noteProducts = new ArrayList<>();



    public DebitNoteDetachedSolver(ContactRepository contactRepository,
                                   AddressRepository addressRepository,
                                   CountryRepository countryRepository,
                                   CompanyRepository companyRepository,
                                   ContractService contractService,
                                   ContractRepository contractRepository,
                                   TemplateRepository templateRepository, DealProductRepository dealProductRepository, CreditDebitTypeRepository creditDebitTypeRepository,
                                   UserService userService,
                                   DetachedNoteRepository detachedNoteRepository) {
        
        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.contractService = contractService;
        this.contractRepository = contractRepository;
        this.templateRepository = templateRepository;
        this.dealProductRepository = dealProductRepository;
        this.creditDebitTypeRepository = creditDebitTypeRepository;
        this.userService = userService;
        this.detachedNoteRepository = detachedNoteRepository;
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
            String dn_code = "DN"+matcher.group(1);
            replacements.put("{debit_note_number}", dn_code + "-" + note.getId());
        } else {
            replacements.put("{debit_note_number}", "");
        }

        replacements.put("{sales_invoice_number}", contract.getCommercialInvoiceNumberFormatted());

        replacements.put("{current_date}", now.format(formatter));

     //   replacements.put("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
        
        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");
        
        replacements.put("{contract_seller_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");

        replacements.put("{contract_total_vat}", "0");

        replacements.put("{country_of_delivery_vat_rate}", "0");

        replacements.put("{country_of_origin}", contractService.getCountryOfOrigin(contract).getName());

        replacements.put("[{debit_note:product_of_the_debit_note}]", subTemplateDebitNoteDetached(contract));

        BigDecimal generalTotal = BigDecimal.valueOf(amount);

        replacements.put("{product_debit_note_total}", currency + " " + currencyFormat.format(generalTotal));
        replacements.put("{product_debit_note_general_total}", currency + " " + currencyFormat.format(generalTotal));

        replacements.put("{notes}", (note.getComplement() == null ? "No notes" : notes));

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

    
    public String subTemplateDebitNoteDetached(Contract contract) throws Exception {
        String methodName = new Object() {}
                    .getClass()
                    .getEnclosingMethod()
                    .getName();

        log.info("Executing SUB TEMPLATE {} ", methodName);

        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.DEBIT_NOTE_DETACHED);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_DEBIT_NOTE_DETACHED,languageId);

        String currency = contract.getSale().getCurrency().getEncodeHtmlSymbol();

        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        DecimalFormat quantityFormat = new DecimalFormat("#,##0.000");
        quantityFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int rowNumber = 1;
        amount = 0.00;
        notes = "";
        
        Double resultQuantity = 0.0;

        for (DetachedNoteDetail detail: note.getDetails()) {
            String html = htmlTemplate;
            DealProduct dp = getDealProduct(detail.getDealProductId());
            CreditDebitType noteType = getNoteType(detail.getCreditDebitTypeId());

            Map<String, String> replacements = new HashMap<>();
            replacements.put("{product_debit_note_number}", String.valueOf(rowNumber));
            replacements.put("{product_debit_note_code}", String.valueOf(dp.getProduct().getCode()));
            replacements.put("{product_debit_note_description}", dp.getProduct().getName());
            replacements.put("{reason}", noteType.getDescription() + (detail.getContainer() == null ? "" : " - " + detail.getContainer()) + (detail.getComplement() == null ? "" : " (" + detail.getComplement() + ")"));
            replacements.put("{product_debit_note_quantity}", "");
            replacements.put("{product_debit_note_price}", "");
            replacements.put("{product_debit_note_amount}", currency + " " + currencyFormat.format(detail.getAmount()));

            for (Map.Entry<String, String> entry : replacements.entrySet()) {

                if (entry.getValue() == null) {
                    entry.setValue("");
                }

                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);

            rowNumber++;
            amount = amount + detail.getAmount().doubleValue();
            
        }//for

        notes = notes + note.getComplement();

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
        log.info("Selecting products to be listed in the Debit Note");

        if (contract.getWeightTolerance() == null) {
            throw new IllegalArgumentException("The weight tolerance value in the contract cannot be null.");
        }

        List<NoteProductDetail> products = new ArrayList<>();

        List<Container> containers = contract.getContainersSummary();

        for (Container container : containers) {
            Double quantityReceived = container.getQuantityReceived();
            Double netWeight = container.getNetWeight();

            if (quantityReceived != null && netWeight != null) {

                BigDecimal received = BigDecimal.valueOf(quantityReceived).setScale(3, RoundingMode.HALF_UP);
                BigDecimal weight = BigDecimal.valueOf(netWeight).setScale(3, RoundingMode.HALF_UP);
                BigDecimal difference = received.subtract(weight).abs();
                BigDecimal tolerance = BigDecimal.valueOf(contract.getWeightTolerance()).setScale(3, RoundingMode.HALF_UP);

                boolean exceedsTolerance = difference.compareTo(tolerance) > 0;

                if ( (received.compareTo(weight) > 0) && exceedsTolerance) {
                    NoteProductDetail detail = new NoteProductDetail(container.getDealProduct(), difference.doubleValue());
                    products.add(detail);
                }
            }
        }

        log.info("{} products found to be listed in the Debit Note", products.size());
        return products;
    }


    private DealProduct selectHigherPriceDealProduct(Contract contract, Long productId) throws Exception {
        log.info("Looking for Product with ID {} and with the highest price", productId);
        return contract.getSale().getProducts().stream()
                .filter(dp -> dp.getProduct().getId().equals(productId))
                .max(Comparator.comparingDouble(DealProduct::getPrice))
                .orElseThrow(() -> new NoSuchElementException("Product not found. ID: " + productId));
    }

    private DealProduct getDealProduct(Long dealProductId) throws NoSuchElementException {
        return dealProductRepository.findById(dealProductId)
                .orElseThrow(() -> new NoSuchElementException("No DealProduct with ID " + dealProductId + " was found"));
    }


    private CreditDebitType getNoteType(Long creditDebitTypeId) throws NoSuchElementException {
        return creditDebitTypeRepository.findById(creditDebitTypeId)
                .orElseThrow(() -> new NoSuchElementException("No CreditDebitType with ID " + creditDebitTypeId + " was found"));
    }


}


