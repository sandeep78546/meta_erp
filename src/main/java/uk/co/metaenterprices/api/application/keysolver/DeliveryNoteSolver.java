package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class DeliveryNoteSolver implements Solver {

    private Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private User user;

    private HttpServletRequest request;


    private final CountryRepository countryRepository;

    private final CompanyRepository companyRepository;

    private final TemplateRepository templateRepository;

    private final UserService userService;

    private final ContractService contractService;

    public DeliveryNoteSolver(CountryRepository countryRepository,
                              CompanyRepository companyRepository,
                              UserService userService,
                              TemplateRepository templateRepository, ContractService contractService) {


        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.userService = userService;
        this.templateRepository = templateRepository;

        this.contractService = contractService;
    }

    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);

        LocalDateTime now = LocalDateTime.now();

        SolverHelper solverHelper = new SolverHelper(replacements);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        Contact buyer = contract.getSale().getContact();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Country saleDestinationCountry = contract.getSale().getAddress().getCountry();

        //Company purchaseMetaCompany = contractService.getMetaCompanyFromContract(contract);
        Company saleMetaCompany = contract.getSale().getMetaCompany();

        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());

        user = userService.findUserByToken(request);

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
        solverHelper.putValue("{company_url_footer}", saleMetaCompany.getArchiveFooterId() != null ? String.valueOf(saleMetaCompany.getArchiveFooterId()):"");
        solverHelper.putValue("{company_stamp}", saleMetaCompany.getArchiveStampId() != null ? String.valueOf(saleMetaCompany.getArchiveStampId()):"");
        solverHelper.putValue("{meta_company_email}", saleMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", saleMetaCompany.getWebSite());
        solverHelper.putValue("{meta_company_eori}", saleMetaCompany.getEoriNumber());

        replacements.put("{user_signature}", (user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()) : ""));
        // replacements.put("{company_stamp}", (saleMetaCompany.getStampFile() != null) ? saleMetaCompany.getStampFile() : "");

        replacements.put("{buyer_name}", (buyer.getName() != null) ? buyer.getName() : "");
        replacements.put("{buyer_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{buyer_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{buyer_address_city}", (saleDestinationAddress.getCity() != null) ? saleDestinationAddress.getCity() : "");
        replacements.put("{buyer_address_postal_code}", (saleDestinationAddress.getPostalCode() != null) ? saleDestinationAddress.getPostalCode() : "");
        replacements.put("{buyer_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");

        replacements.put("{current_date}", now.format(formatter));
        replacements.put("{proforma_invoice_date}", contract.getSalesInvoiceDate().format(formatter));
        replacements.put("{proforma_invoice_number}", contract.getProformaInvoiceNumberFormatted());
        replacements.put("{contract_code}", contract.getOrderCode());

        replacements.put("[{subtemplate:delyvery_note_products}]", subTemplateDeliveryNote(contract));

        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    private void castObjects(Object... objects) {
        for (Object o : objects) {
            if (o instanceof Contract) {
                this.contract = (Contract) o;
            } // if
            if (o instanceof HttpServletRequest) {
                this.request = (HttpServletRequest) o;
            } // if
        } // for
    }

    private String subTemplateDeliveryNote(Contract contract) throws Exception {

        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        DecimalFormat quantityFormat = new DecimalFormat("#,##0.000");
        quantityFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));
        String methodName = new Object() {}
                .getClass()
                .getEnclosingMethod()
                .getName();

        log.info("Executing SUB TEMPLATE {} ", methodName);

        StringBuilder builder = new StringBuilder();
        Long languageId = findLanguageId(contract, TemplateTypeEnum.DELIVERY_NOTE);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.DELIVERY_NOTE_PRODUCT,languageId);

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        int counter = 1;
        for (DealProduct dealProduct : contract.getSale().getProducts()) {
            Map<String, String> replacements = new HashMap<>();
            String html = htmlTemplate;


            replacements.put("{delivery_note_product_number}", String.valueOf(counter));
            //replacements.put("{delivery_note_product_name}", (dealProduct.getProduct().getName() != null ? dealProduct.getProduct().getName() : "") + "\n" + " - HS Code: \n" + (dealProduct.getProduct().getHsCode() != null ? dealProduct.getProduct().getHsCode() : "") + "\n - Material code: \n" + (dealProduct.getProduct().getEuListOfWastes() != null ? dealProduct.getProduct().getEuListOfWastes() : ""));
            replacements.put("{dp_product_description}", dealProduct.getDescription() != null && !dealProduct.getDescription().isEmpty() ? dealProduct.getDescription() : " ");
            replacements.put("{delivery_note_product_quantity}", (dealProduct.getQuantity() != null ? quantityFormat.format(dealProduct.getQuantity()) : ""));

            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);
            counter++;
        }

        return builder.toString();
    }

}
