package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

@Service
public class PurchaseOrderSolver implements Solver {
    
    private Map<String, String> replacements = new HashMap<>();
    
    private Contract contract;
    
    private User user;
    
    private HttpServletRequest request;
    
    private final ContactRepository contactRepository;

    private final AddressRepository addressRepository;

    private final CountryRepository countryRepository;
    
    private final CompanyRepository companyRepository;

    private final TemplateRepository templateRepository;
    
    
    private final UserService userService;
    


    public PurchaseOrderSolver(ContactRepository contactRepository,
                                    AddressRepository addressRepository,
                                    CountryRepository countryRepository,
                                    CompanyRepository companyRepository,
                                    UserService userService,
                               TemplateRepository templateRepository) {
        
        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.userService = userService;
        this.templateRepository = templateRepository;
        
    }

    
    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
        
        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        //Contact purchaseContact = contract.getPurchase().getContact();

        Contact purchaseContact = contactRepository.getReferenceById(contract.getPurchase().getContact().getId());
        Address purchaseOriginAddress = contract.getPurchase().getAddress();
        Representative contactRepresentative = contract.getPurchase().getContactRepresentative();
        Country purchaseCountry = contract.getPurchase().getAddress().getCountry();
        Company purchaseMetaCompany = companyRepository.getReferenceById(contract.getPurchase().getMetaCompany().getId());
        Country purchaseMetaCompanyCountry = countryRepository.getReferenceById(purchaseMetaCompany.getCountryId());
        user = userService.findUserByToken(request);

        solverHelper.putValue("{company_url_logo}", String.valueOf(purchaseMetaCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}",purchaseMetaCompany.getName());
        solverHelper.putValue("{meta_company_number}", purchaseMetaCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", purchaseMetaCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", purchaseMetaCompany.getAddress().getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", purchaseMetaCompany.getAddress().getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", purchaseMetaCompany.getAddress().getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", purchaseMetaCompany.getAddress().getCity());
        solverHelper.putValue("{meta_company_address_state}", purchaseMetaCompany.getAddress().getState());
        solverHelper.putValue("{meta_company_country}", purchaseMetaCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", purchaseMetaCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", purchaseMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", purchaseMetaCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", purchaseMetaCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", purchaseMetaCompany.getEoriNumber());

        replacements.put("{contract_buyer_name}", (purchaseContact.getName() != null) ? purchaseContact.getName() : "");
        replacements.put("{contract_buyer_address_line1}", (purchaseOriginAddress.getAddressLine1() != null) ? purchaseOriginAddress.getAddressLine1() : "");
        replacements.put("{contract_buyer_address_line2}", (purchaseOriginAddress.getAddressLine2() != null) ? purchaseOriginAddress.getAddressLine2() : "");
        replacements.put("{contract_buyer_address_city}", (purchaseOriginAddress.getCity() != null) ? purchaseOriginAddress.getCity() : "");
        replacements.put("{contract_buyer_address_postal_code}", (purchaseOriginAddress.getPostalCode() != null) ? purchaseOriginAddress.getPostalCode() : "");
        replacements.put("{contract_buyer_address_state}", (purchaseOriginAddress.getState() != null) ? purchaseOriginAddress.getState() : "");
        replacements.put("{contract_buyer_address_country}", (purchaseCountry.getName() != null) ? purchaseCountry.getName() : "");
        replacements.put("{contract_buyer_contact_person}", (contactRepresentative.getName() != null) ? (contactRepresentative.getName()) : "");
        replacements.put("{contract_buyer_contact_person_phone_number}", (contactRepresentative.getPhone() != null) ? (contactRepresentative.getPhone()) : "");

        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contact_code_meta}", (purchaseMetaCompany.getCode() != null) ? purchaseMetaCompany.getCode() : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");
        replacements.put("{contract_currency}", evaluate(contract.getPurchase().getCurrency().getDescription()));
        replacements.put("{contract_payment_type}", evaluate(contract.getPurchase().getPaymentType().getDescription()));

        if (contract.getPurchase().getPaymentTerms() != null) {
            replacements.put("{contract_buyer_payment_terms}", (contract.getPurchase().getPaymentTerms() != null) ? contract.getPurchase().getPaymentTerms() : "");
        } else {
            replacements.put("{contract_buyer_payment_terms}", (contract.getPurchase().getPaymentType().getDescription() != null) ? contract.getPurchase().getPaymentType().getDescription() : "");
        }

        replacements.put("[{purchase_order:purchase_order_products}]", subTemplatePurchaseOrder(contract));

/*        DealProduct dealProduct = contract.getPurchase().getProducts().get(0);
        replacements.put("{contract_product_code}", ((dealProduct.getProduct().getCode() != null) ? (dealProduct.getProduct().getCode()) : ""));
        replacements.put("{contract_product_name}", ((dealProduct.getProduct().getName() != null) ? (dealProduct.getProduct().getName()) : ""));
        replacements.put("{contract_product_price}", ((dealProduct.getPrice()) != null) ? (currencyFormat.format(dealProduct.getPrice())) : "");
        replacements.put("{contract_product_quantity}", (dealProduct.getQuantity() != null ? String.valueOf(dealProduct.getQuantity()) : ""));
        replacements.put("{contract_product_measure}", ((dealProduct.getProduct().getUOM()) != null) ? (dealProduct.getProduct().getUOM()) : "");
        replacements.put("{contract_product_total_price}", ((dealProduct.getTotalPrice()) != null) ? (currencyFormat.format(dealProduct.getTotalPrice())) : "");
        replacements.put("{contract_product_quality}", ((dealProduct.getQuality()) != null) ? (dealProduct.getQuality()) : "");
        replacements.put("{contract_product_packing}", ((dealProduct.getPacking()) != null) ? (dealProduct.getPacking()) : "");*/

        replacements.put("{company_manager_name}", user.getName());
        replacements.put("{company_manager_stamp_signature}", user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()): "");
        replacements.put("{company_occupation}", user.getOccupation());
        replacements.put("{company_email}", user.getUsername());
        replacements.put("{company_url_footer}", String.valueOf(purchaseMetaCompany.getArchiveFooterId()));

        replacements.put("{user_name}", (user.getName() != null) ? user.getName() : "");
        replacements.put("{user_email}", (user.getUsername() != null) ? user.getUsername() : "");
        // replacements.put("{user_signature}", (user.getSignatureFile() != null) ? user.getSignatureFile() : "");
        replacements.put("{user_signature}", user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()): "");

        replacements.put("{company_stamp}", (purchaseMetaCompany.getArchiveStampId() != null) ? String.valueOf(purchaseMetaCompany.getArchiveStampId()) : "");
        replacements.put("{date}", LocalDateTime.now().format(formatter));
        Double totalAmount = 0.0;
        for(DealProduct dp: contract.getPurchase().getProducts()){
            totalAmount += dp.getQuantity() * dp.getPrice();
        }

        replacements.put("{contract_buyer_total_price}", currencyFormat.format(totalAmount));
        replacements.put("{contract_buyer_incoterms}", contract.getPurchase().getIncoterms());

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

    private String subTemplatePurchaseOrder(Contract contract) throws Exception {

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
        Long languageId = findLanguageId(contract, TemplateTypeEnum.PURCHASE_ORDER);
        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.PRODUCT_PURCHASE_ORDER_TABLE,languageId);

        byte[] decodedBytes = Base64.getDecoder().decode(template.getContent());
        String htmlTemplate = new String(decodedBytes);

        for (DealProduct dealProduct : contract.getPurchase().getProducts()) {
            Map<String, String> replacements = new HashMap<>();
            String html = htmlTemplate;

            Contact purchaseContact = contactRepository.getReferenceById(contract.getPurchase().getContact().getId());


            //replacements.put("{contract_product_code}", ((dealProduct.getProduct().getCode() != null) ? (dealProduct.getProduct().getCode()) : ""));
            //replacements.put("{contract_product_name}", ((dealProduct.getProduct().getName() != null) ? (dealProduct.getProduct().getName()) : ""));
            replacements.put("{dp_product_description}", ((dealProduct.getDescription() != null) ? (dealProduct.getDescription()) : ""));
            replacements.put("{contract_product_price}", ((dealProduct.getPrice()) != null) ? (currencyFormat.format(dealProduct.getPrice())) : "");
            replacements.put("{contract_product_quantity}", (dealProduct.getQuantity() != null ? quantityFormat.format(dealProduct.getQuantity()) : ""));
            replacements.put("{contract_product_measure}", ((dealProduct.getProduct().getUOM()) != null) ? (dealProduct.getProduct().getUOM()) : "");
            replacements.put("{contract_product_total_price}", ((dealProduct.getTotalPrice()) != null) ? (currencyFormat.format(dealProduct.getTotalPrice())) : "");
            replacements.put("{contract_product_quality}", ((dealProduct.getQuality()) != null) ? (dealProduct.getQuality()) : "");
            replacements.put("{contract_product_packing}", ((dealProduct.getPacking()) != null) ? (dealProduct.getPacking()) : "");
            replacements.put("{contract_currency}", ((contract.getPurchase().getCurrency().getDescription()) != null) ? (contract.getPurchase().getCurrency().getDescription()) : "");

            replacements.put("{contract_buyer_name}", (purchaseContact.getName() != null) ? purchaseContact.getName() : "");

            for (Map.Entry<String, String> entry : replacements.entrySet()) {
                html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
            }

            builder.append(html);


        }

        return builder.toString();
    }

}
