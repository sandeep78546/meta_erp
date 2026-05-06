package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PsicSolver implements Solver {
    
    private Map<String, String> replacements = new HashMap<>();
    
    private Contract contract;

    private User user;
    
    private HttpServletRequest request;
    
    private final CountryRepository countryRepository;
    
    private final UserService userService;
    

    public PsicSolver(
                                    CountryRepository countryRepository,
                                    UserService userService) {

        this.countryRepository = countryRepository;
        this.userService = userService;
        
    }

    
    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
        
        castObjects(objects);

        Contact sellerContact = contract.getSale().getContact();
        Company salesCompany = contract.getSale().getMetaCompany();
        Country salesCompanyCountry = countryRepository.getReferenceById(salesCompany.getCountryId());
        Address sellerAddress = contract.getSale().getAddress();
        Country sellerCountry = sellerContact.getAddresses().get(0).getCountry();
        user = userService.findUserByToken(request);


        replacements.put("{contract_sales_company_name}", evaluate(salesCompany.getName()));
        replacements.put("{contract_sales_company_address_line1}", evaluate(salesCompany.getAddress().getAddressLine1()));
        replacements.put("{contract_sales_company_address_line2}", evaluate(salesCompany.getAddress().getAddressLine2()));
        replacements.put("{contract_sales_company_address_city}", evaluate(salesCompany.getAddress().getCity()));
        replacements.put("{contract_sales_company_country}", evaluate(salesCompanyCountry.getName()));
        replacements.put("{contract_sales_company_number}", evaluate(salesCompany.getCompanyNumber()));
        replacements.put("{contract_sales_company_email}", evaluate(salesCompany.getEmail()));

        replacements.put("{contract_seller_name}", (sellerContact.getName() != null) ? sellerContact.getName() : "");

        replacements.put("{contract_seller_address_line1}", (sellerAddress.getAddressLine1() != null) ? sellerAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (sellerAddress.getAddressLine2() != null) ? sellerAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_city}", (sellerAddress.getCity() != null) ? sellerAddress.getCity() : "");
        replacements.put("{contract_seller_address_state}", evaluate(sellerAddress.getState()));
        replacements.put("{contract_seller_address_postal_code}", evaluate(sellerAddress.getPostalCode()));
        replacements.put("{contract_seller_address_country}", (sellerCountry.getName() != null) ? sellerCountry.getName() : "");

        if (!sellerAddress.getRepresentatives().isEmpty()) {
            var sellerRepresentative = sellerAddress.getRepresentatives().get(0);
            replacements.put("{contract_seller_contact_person}", (sellerRepresentative.getName() != null) ? (sellerRepresentative.getName()) : "");
            replacements.put("{contract_seller_contact_person_phone_number}", (sellerRepresentative.getPhone() != null) ? (sellerRepresentative.getPhone()) : "");
            replacements.put("{contract_seller_contact_person_email}", (sellerRepresentative.getEmail() != null) ? (sellerRepresentative.getEmail()) : "");
        }


        //replacements.put("{contract_country_of_origin}", (contract.getPurchase().getAddress().getCountry() != null ? contract.getPurchase().getAddress().getCountry().getName() : ""));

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


