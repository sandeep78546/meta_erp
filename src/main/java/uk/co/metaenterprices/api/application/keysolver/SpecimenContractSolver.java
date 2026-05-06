package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.repository.*;

import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SpecimenContractSolver implements Solver {
    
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
    
    private double amount = 0;
    
    private Set<String> productCodes = new HashSet<>();
    


    public SpecimenContractSolver(ContactRepository contactRepository,
                                    AddressRepository addressRepository,
                                    CountryRepository countryRepository,
                                    CompanyRepository companyRepository,
                                    TemplateRepository templateRepository,
                                    UserService userService) {
        
        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.templateRepository = templateRepository;
        this.userService = userService;
        
    }

    
    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
        
        castObjects(objects);

        SolverHelper solverHelper = new SolverHelper(replacements);

        DecimalFormat currencyFormat = new DecimalFormat("0.00");
        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Company salesCompany = contract.getSale().getMetaCompany();
        Country salesCompanyCountry = countryRepository.getReferenceById(salesCompany.getCountryId());
        Contact sellerContact = contract.getSale().getContact();
        Address sellerAddress = contract.getSale().getAddress();
        Country sellerCountry = sellerContact.getAddresses().get(0).getCountry();
        user = userService.findUserByToken(request);

        solverHelper.putValue("{meta_company_name}",salesCompany.getName());
        solverHelper.putValue("{meta_company_number}", salesCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", salesCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", salesCompany.getAddress().getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", salesCompany.getAddress().getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", salesCompany.getAddress().getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", salesCompany.getAddress().getCity());
        solverHelper.putValue("{meta_company_address_state}", salesCompany.getAddress().getState());
        solverHelper.putValue("{meta_company_country}", salesCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", salesCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", salesCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", salesCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", salesCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", salesCompany.getEoriNumber());

        replacements.put("{company_url_logo}", String.valueOf(salesCompany.getArchiveLogoId()));
        replacements.put("{company_url_footer}", String.valueOf(salesCompany.getArchiveFooterId()));

        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");

        replacements.put("{contract_sales_company_name}", salesCompany.getName());
        replacements.put("{contract_sales_company_address_line1}", salesCompany.getAddress().getAddressLine1());
        replacements.put("{contract_sales_company_address_line2}", salesCompany.getAddress().getAddressLine2());
        replacements.put("{contract_sales_company_country}", (salesCompanyCountry.getName() != null) ? salesCompanyCountry.getName() : "");

        replacements.put("{contract_seller_vat_number}", (sellerContact.getVat() != null) ? sellerContact.getVat() : "");
        replacements.put("{contract_seller_name}", (sellerContact.getName() != null) ? sellerContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (sellerAddress.getAddressLine1() != null) ? sellerAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (sellerAddress.getAddressLine2() != null) ? sellerAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_state}", (sellerAddress.getState() != null) ? sellerAddress.getState() : "");
        replacements.put("{contract_seller_address_country}", (sellerCountry.getName() != null) ? sellerCountry.getName() : "");

        replacements.put("{user_signature}", (user.getArchiveSignatureId() != null) ? String.valueOf(user.getArchiveSignatureId()) : "");
        replacements.put("{company_stamp}", (salesCompany.getArchiveStampId() != null) ? String.valueOf(salesCompany.getArchiveStampId()) : "");


        replacements.put("{contract_sales_invoice_date}", contract.getSalesInvoiceDate().format(formatter));

        // creation of description for products
        if (!contract.getSale().getProducts().isEmpty()) {
            // Product product = contract.getSale().getProducts().get(0).getProduct();
            StringBuilder description = new StringBuilder();
            StringBuilder baseCodeAnnexIX = new StringBuilder();
            StringBuilder euListOfWastes = new StringBuilder();
            for(DealProduct dealProduct:contract.getSale().getProducts()){
                String separator = description.length() == 0 ? "": " / ";
                description.append(separator.concat(dealProduct.getProduct().getName() != null ? dealProduct.getProduct().getName() : ""));
                baseCodeAnnexIX.append(separator.concat(dealProduct.getProduct().getBaseCodeAnnexIX() != null ? dealProduct.getProduct().getBaseCodeAnnexIX() : ""));
                euListOfWastes.append(separator.concat(dealProduct.getProduct().getEuListOfWastes() != null ? dealProduct.getProduct().getEuListOfWastes() : ""));
            }

            replacements.put("{seller_single_product_name}", description.toString());
            replacements.put("{seller_single_product_baseCodeAnnexIX}", baseCodeAnnexIX.toString());
            replacements.put("{seller_single_product_euListOfWastes}", euListOfWastes.toString());
        }//if
        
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
    
}


