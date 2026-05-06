package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.ContractService;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ExportLiabilitySolver implements Solver {

    private Map<String, String> replacements = new HashMap<>();

    private Contract contract;

    private User user;

    private HttpServletRequest request;

    private final CountryRepository countryRepository;

    private final UserService userService;

    private final ContractService contractService;

    public ExportLiabilitySolver(CountryRepository countryRepository,
                                 UserService userService, ContractService contractService) {

        this.countryRepository = countryRepository;
        this.userService = userService;
        this.contractService = contractService;
    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);

        SolverHelper solverHelper = new SolverHelper(replacements);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        LocalDateTime now = LocalDateTime.now();

        Company metaCompany = contract.getSale().getMetaCompany();
        Address metaCompanyAddress = contract.getSale().getMetaCompany().getAddress();

        Contact saleContact = contract.getSale().getContact();
        Address saleDestinationAddress = contract.getSale().getAddress();
        Country saleDestinationCountry = contract.getSale().getAddress().getCountry();
        Country saleMetaComapanyCountry = countryRepository.getReferenceById(contract.getSale().getMetaCompany().getCountryId());
        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country saleMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        user = userService.findUserByToken(request);

        // Verifica o tipo do contrato
        ContractTypeEnum contractType = contract.getType(); // Obtém o tipo do contrato

        if (contractType == ContractTypeEnum.BUY_AND_SELL) {
            // Preenche os dados do supplier a partir de purchase
            Contact supplyer = contractService.getBuyerFromContract(contract);
            Address supplyerAddress = supplyer.getAddresses().get(0);
            Country supplyerCountry = contractService.getCountryOfOrigin(contract);

            replacements.put("{supplier_name}", supplyer.getName() != null ? supplyer.getName() : "");
            replacements.put("{supplier_address_line1}", (supplyerAddress != null && supplyerAddress.getAddressLine1() != null) ? supplyerAddress.getAddressLine1() : "");
            replacements.put("{supplier_address_line2}", (supplyerAddress != null && supplyerAddress.getAddressLine2() != null) ? supplyerAddress.getAddressLine2() : "");
            replacements.put("{supplier_address_city}", (supplyerAddress != null && supplyerAddress.getCity() != null) ? supplyerAddress.getCity() : "");
            replacements.put("{supplier_address_postal_code}", (supplyerAddress != null && supplyerAddress.getPostalCode() != null) ? supplyerAddress.getPostalCode() : "");
            replacements.put("{supplier_address_state}", (supplyerAddress != null && supplyerAddress.getState() != null) ? supplyerAddress.getState() : "");
            replacements.put("{supplier_address_country}", (supplyerCountry != null && supplyerCountry.getName() != null) ? supplyerCountry.getName() : "");
        } else {
            // Preenche os dados do supplier com valores vazios
            replacements.put("{supplier_name}", " * ");
            replacements.put("{supplier_address_line1}", " * ");
            replacements.put("{supplier_address_line2}", " * ");
            replacements.put("{supplier_address_city}", " * ");
            replacements.put("{supplier_address_postal_code}", " * ");
            replacements.put("{supplier_address_state}", " * ");
            replacements.put("{supplier_address_country}", " * ");
        }

        solverHelper.putValue("{company_url_logo}", String.valueOf(metaCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}",metaCompany.getName().toUpperCase());
        solverHelper.putValue("{meta_company_number}", metaCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", metaCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", metaCompanyAddress.getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", metaCompanyAddress.getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", metaCompanyAddress.getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", metaCompanyAddress.getCity());
        solverHelper.putValue("{meta_company_address_state}", metaCompanyAddress.getState());
        solverHelper.putValue("{meta_company_country}", saleMetaCompanyCountry.getName());
        solverHelper.putValue("{meta_company_tel}", metaCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", metaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", metaCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", metaCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", metaCompany.getEoriNumber());

        replacements.put("{current_date}", formatter.format(now));
        replacements.put("{company_url_footer}", String.valueOf(saleMetaCompany.getArchiveFooterId()));
        replacements.put("{origin_country}", saleMetaComapanyCountry.getName());

        replacements.put("{contract_sales_invoice_date}", (contract.getSalesInvoiceDate() != null) ? contract.getSalesInvoiceDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");

        replacements.put("{contract_sales_company_name}", saleMetaCompany.getName());
        replacements.put("{contract_sales_company_address_line1}", saleMetaCompany.getAddress().getAddressLine1());
        replacements.put("{contract_sales_company_address_line2}", saleMetaCompany.getAddress().getAddressLine2());
        replacements.put("{contract_sales_company_country}", saleMetaComapanyCountry.getName());

        replacements.put("{contract_seller_name}", (saleContact.getName() != null) ? saleContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (saleDestinationAddress.getAddressLine1() != null) ? saleDestinationAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (saleDestinationAddress.getAddressLine2() != null) ? saleDestinationAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_country}", (saleDestinationCountry.getName() != null) ? saleDestinationCountry.getName() : "");

        replacements.put("{user_name}", (user.getName() != null ? user.getName() : ""));
        replacements.put("{user_email}", (user.getUsername() != null ? user.getUsername() : ""));
        replacements.put("{user_signature}", user.getArchiveSignatureId() != null ? String.valueOf(user.getArchiveSignatureId()) : "");
        replacements.put("{company_stamp}", saleMetaCompany.getArchiveStampId() != null ? String.valueOf(saleMetaCompany.getArchiveStampId()) : "");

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

}


