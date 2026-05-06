package uk.co.metaenterprices.api.application.keysolver;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.UserService;
import uk.co.metaenterprices.api.application.keysolver.helper.SolverHelper;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class TransportOrderSolver implements Solver {

    private final ContractRepository contractRepository;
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


    public TransportOrderSolver(ContactRepository contactRepository,
                                AddressRepository addressRepository,
                                CountryRepository countryRepository,
                                CompanyRepository companyRepository,
                                TemplateRepository templateRepository,
                                UserService userService, ContractRepository contractRepository) {

        this.contactRepository = contactRepository;
        this.addressRepository = addressRepository;
        this.countryRepository = countryRepository;
        this.companyRepository = companyRepository;
        this.templateRepository = templateRepository;
        this.userService = userService;
        this.contractRepository = contractRepository;
    }


    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {

        castObjects(objects);
        SolverHelper solverHelper = new SolverHelper(replacements);

        DecimalFormat currencyFormat = new DecimalFormat("#,##0.00");
        currencyFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        Contact sellerContact = contract.getSale().getContact();
        //Contact buyerContact = contract.getPurchase().getContact();
        //Address buyerAddress = contract.getPurchase().getAddress();
        Company salesCompany = contract.getSale().getMetaCompany();
        Country salesCompanyCountry = countryRepository.getReferenceById(salesCompany.getCountryId());

        Company saleMetaCompany = contract.getSale().getMetaCompany();
        Country salesMetaCompanyCountry = countryRepository.getReferenceById(saleMetaCompany.getCountryId());
        Address sellerAddress = contract.getSale().getShippingAddress();
        //Country buyerCountry = buyerContact.getAddresses().get(0).getCountry();
        Country sellerCountry = sellerAddress.getCountry();
        user = userService.findUserByToken(request);

        solverHelper.putValue("{company_url_logo}", String.valueOf(saleMetaCompany.getArchiveLogoId()));
        solverHelper.putValue("{meta_company_name}",saleMetaCompany.getName());
        solverHelper.putValue("{meta_company_number}", saleMetaCompany.getCompanyNumber());
        solverHelper.putValue("{meta_company_vat}", saleMetaCompany.getVatNumber());
        solverHelper.putValue("{meta_company_address_line1}", saleMetaCompany.getAddress().getAddressLine1());
        solverHelper.putValue("{meta_company_address_line2}", saleMetaCompany.getAddress().getAddressLine2());
        solverHelper.putValue("{meta_company_address_postal_code}", saleMetaCompany.getAddress().getPostalCode());
        solverHelper.putValue("{meta_company_address_city}", saleMetaCompany.getAddress().getCity());
        solverHelper.putValue("{meta_company_address_state}", saleMetaCompany.getAddress().getState());
        solverHelper.putValue("{meta_company_country}", saleMetaCompany.getName());
        solverHelper.putValue("{meta_company_tel}", saleMetaCompany.getPhoneNumber());
        solverHelper.putValue("{meta_company_email}", saleMetaCompany.getEmail());
        solverHelper.putValue("{meta_company_website}", saleMetaCompany.getWebSite());
        solverHelper.putValue("{meta_company_fax}", saleMetaCompany.getFaxNumber());
        solverHelper.putValue("{meta_company_eori}", saleMetaCompany.getEoriNumber());


        replacements.put("{company_url_footer}", String.valueOf(salesCompany.getArchiveFooterId()));

        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        replacements.put("{contract_code}", (contract.getOrderCode() != null) ? contract.getOrderCode() : "");

        if (saleMetaCompany != null) {
            replacements.put("{contract_purchase_company_number}", evaluate(saleMetaCompany.getCompanyNumber()));
            replacements.put("{contract_purchase_company_vat_number}", evaluate(saleMetaCompany.getVatNumber()));
            replacements.put("{contract_purchase_company_phone_number}", evaluate(saleMetaCompany.getPhoneNumber()));
            replacements.put("{contract_purchase_company_fax_number}", evaluate(saleMetaCompany.getFaxNumber()));
            replacements.put("{contract_purchase_company_email}", evaluate(saleMetaCompany.getEmail()));

            replacements.put("{contract_purchase_company_name}", saleMetaCompany.getName() != null ? saleMetaCompany.getName() : "");
            replacements.put("{contract_purchase_company_address_line1}", saleMetaCompany.getAddress().getAddressLine1() != null ? saleMetaCompany.getAddress().getAddressLine1() : "");
            replacements.put("{contract_purchase_company_address_line2}", saleMetaCompany.getAddress().getAddressLine2() != null ? saleMetaCompany.getAddress().getAddressLine2() : "");
            replacements.put("{contract_purchase_company_country}", saleMetaCompany.getName() != null ? saleMetaCompany.getName() : "");
            replacements.put("{contract_purchase_company_web_site}", saleMetaCompany.getWebSite() != null ? saleMetaCompany.getWebSite() : "");
        }//if

        replacements.put("{contract_sales_company_name}", evaluate(salesCompany.getName()));
        replacements.put("{contract_sales_company_address_line1}", evaluate(saleMetaCompany.getAddress().getAddressLine1()));
        replacements.put("{contract_sales_company_address_line2}", evaluate(saleMetaCompany.getAddress().getAddressLine2()));
        replacements.put("{contract_sales_company_country}", evaluate(salesCompanyCountry.getName()));
        replacements.put("{contract_sales_company_number}", evaluate(saleMetaCompany.getCompanyNumber()));
        replacements.put("{contract_sales_company_vat_number}", evaluate(saleMetaCompany.getVatNumber()));
        replacements.put("{contract_sales_company_phone_number}", evaluate(saleMetaCompany.getPhoneNumber()));
        replacements.put("{contract_sales_company_fax_number}", evaluate(saleMetaCompany.getFaxNumber()));
        replacements.put("{contract_sales_company_email}", evaluate(saleMetaCompany.getEmail()));
        replacements.put("{contract_sales_company_web_site}", evaluate(saleMetaCompany.getWebSite()));

        Contact buyerContact = null;
        Address buyerAddress = null;
        Country buyerCountry = null;

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {

            buyerContact = contract.getPurchase().getContact();
            buyerAddress = contract.getPurchase().getAddress();
            buyerCountry = buyerAddress.getCountry();
        } else if (contract.getType().equals(ContractTypeEnum.SELL)) {

            if (contract.getSale().getProducts().get(0).getAssociatedContractId() != null) {
                Contract purchaseContract = contractRepository.getReferenceById(contract.getSale().getProducts().get(0).getAssociatedContractId());
                buyerContact = purchaseContract.getPurchase().getContact();
                buyerAddress = purchaseContract.getPurchase().getAddress();
                buyerCountry = buyerAddress.getCountry();
            } else {
                throw new Exception("No purchase contract found for sell contract");
            }
        }

        assert buyerContact != null;
        replacements.put("{contract_buyer_name}", (buyerContact.getName() != null) ? buyerContact.getName() : "");
        replacements.put("{contract_buyer_address_line1}", (buyerAddress.getAddressLine1() != null) ? buyerAddress.getAddressLine1() : "");
        replacements.put("{contract_buyer_address_line2}", (buyerAddress.getAddressLine2() != null) ? buyerAddress.getAddressLine2() : "");
        replacements.put("{contract_buyer_address_city}", (buyerAddress.getCity() != null) ? buyerAddress.getCity() : "");
        replacements.put("{contract_buyer_address_country}", (buyerCountry.getName() != null) ? buyerCountry.getName() : "");

        if (!buyerAddress.getRepresentatives().isEmpty()) {
            var buyerRepresentative = buyerAddress.getRepresentatives().get(0);
            replacements.put("{contract_buyer_contact_person}", (buyerRepresentative.getName() != null) ? (buyerRepresentative.getName()) : "");
            replacements.put("{contract_buyer_contact_person_phone_number}", (buyerRepresentative.getPhone() != null) ? (buyerRepresentative.getPhone()) : "");
            replacements.put("{contract_buyer_contact_person_email}", (buyerRepresentative.getEmail() != null) ? (buyerRepresentative.getEmail()) : "");
        }

        if (!sellerAddress.getRepresentatives().isEmpty()) {
            Representative sellerRepresentative = sellerAddress.getRepresentatives().get(0);
            replacements.put("{contract_seller_contact_person}", (sellerRepresentative.getName() != null) ? (sellerRepresentative.getName()) : "");
            replacements.put("{contract_seller_contact_person_phone_number}", (sellerRepresentative.getPhone() != null) ? (sellerRepresentative.getPhone()) : "");
            replacements.put("{contract_seller_contact_person_email}", (sellerRepresentative.getEmail() != null) ? (sellerRepresentative.getEmail()) : "");
        }

        replacements.put("{contract_weights}", weights(contract));

        replacements.put("{contract_hscodes}", hsCodes(contract));

        replacements.put("{contract_seller_address_google_search}", (sellerAddress.getForGoogleMapsSearch() != null) ? "For google map search cirilic: \n" + sellerAddress.getForGoogleMapsSearch() : "");

        replacements.put("{contract_seller_name}", (sellerContact.getName() != null) ? sellerContact.getName() : "");
        replacements.put("{contract_seller_address_line1}", (sellerAddress.getAddressLine1() != null) ? sellerAddress.getAddressLine1() : "");
        replacements.put("{contract_seller_address_line2}", (sellerAddress.getAddressLine2() != null) ? sellerAddress.getAddressLine2() : "");
        replacements.put("{contract_seller_address_city}", (sellerAddress.getCity() != null) ? sellerAddress.getCity() : "");
        replacements.put("{contract_seller_address_country}", (sellerCountry.getName() != null) ? sellerCountry.getName() : "");

        replacements.put("{contract_country_of_origin}", (buyerCountry.getName() != null) ? (buyerCountry.getName()) : "");

        if (!contract.getSale().getProducts().isEmpty()) {
            Product product = contract.getSale().getProducts().get(0).getProduct();
            replacements.put("{seller_single_product_name}", product.getName());
            replacements.put("{seller_single_product_baseCodeAnnexIX}", product.getBaseCodeAnnexIX());
            replacements.put("{seller_single_product_euListOfWastes}", product.getEuListOfWastes());
            replacements.put("{seller_single_product_HSCode}", product.getHsCode());
        }//if

        replacements.put("{contract_transport_price_agreed}", contract.getTransportPriceAgreed() != null ? currencyFormat.format(contract.getTransportPriceAgreed()) : "");
        replacements.put("{contract_transport_notes}", contract.getTransportNotes() != null ? contract.getTransportNotes() : "");
        replacements.put("{contract_transport_special_notes}", contract.getTransportSpecialNotes() != null ? contract.getTransportSpecialNotes() : "");
        replacements.put("{contract_transport_loading_date}", contract.getLoadingDate() != null ? contract.getLoadingDate().format(formatter) : "");

        replacements.put("{contract_currency}", (contract.getSale().getCurrency() != null) ? contract.getSale().getCurrency().getDescription() : "");
        replacements.put("{contract_delivery_terms}", evaluate(contract.getSale().getIncoterms()));

        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    private String weights(Contract contract) {
        StringBuilder weights = new StringBuilder();

        DecimalFormat decimalFormat = new DecimalFormat("0.000");
        decimalFormat.setDecimalFormatSymbols(DecimalFormatSymbols.getInstance(Locale.ENGLISH));

        for (DealProduct dp : contract.getSale().getProducts()) {
            String desc =  decimalFormat.format(dp.getQuantity())
                    .concat(dp.getProduct().getUOM() != null? dp.getProduct().getUOM() : "")
                    .concat(" ")
                    .concat(dp.getProduct().getName());
            if(weights.length() != 0){
                weights.append(" / ");
            }
            weights.append(desc);
        }

        return weights.toString();
    }

    private String hsCodes(Contract contract) {
        StringBuilder hsCodes = new StringBuilder();

        for (DealProduct dp : contract.getSale().getProducts()) {
            if(hsCodes.length() != 0) hsCodes.append(" - ");
            hsCodes.append(dp.getProduct().getHsCode());
        }

        return hsCodes.toString();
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


