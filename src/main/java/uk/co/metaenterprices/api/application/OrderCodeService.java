package uk.co.metaenterprices.api.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ProductCategoryEnum;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.domain.repository.ContractOrderCodeSequenceRepository;

import java.time.Year;
import java.util.NoSuchElementException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OrderCodeService {

    private final ContractOrderCodeSequenceRepository contractOrderCodeSequenceRepository;
    private final CompanyRepository companyRepository;

    private static final Logger log = LoggerFactory.getLogger(OrderCodeService.class);

    public OrderCodeService(ContractOrderCodeSequenceRepository contractOrderCodeSequenceRepository, CompanyRepository companyRepository) {
        this.contractOrderCodeSequenceRepository = contractOrderCodeSequenceRepository;
        this.companyRepository = companyRepository;
    }

    public String orderCodeGenerator(Contract contract) {
        log.info("Generating Order Code");

        Integer year1 = Year.now().getValue();
        ContractOrderCodeSequence contractOrderCodeSequence =
                contractOrderCodeSequenceRepository.findByYear(year1);

        Integer contractDiffId = contractOrderCodeSequence.getLastId();

        Deal deal = selectDeal(contract);

        if (deal == null) {
            throw new IllegalStateException("Either Purchase or Sale is missing");
        }

        if (deal.getAddress() == null) {
            throw new IllegalStateException("Contact Address is missing");
        }

        if (deal.getMetaCompany() == null) {
            throw new IllegalStateException("Meta Company information is missing");
        }

        Long companyId = deal.getMetaCompany().getId();
        Company company =
                companyRepository.findById(companyId).orElseThrow(() -> new NoSuchElementException(
                        String.format("Company with ID %s was not found", companyId)));

        String productCategory = getProductCategoryLabel(deal);

        String year = Year.now().toString().substring(2, 4);
        String contractId = String.valueOf(contract.getId() - contractDiffId);

        log.info("Order Code generated");

        return formatOrderCode(company.getCode(), productCategory, year, contractId);
    }

    public String updateOrderCode(Contract contract) {
        log.info("Updating Order Code");

        Pattern pattern = Pattern.compile("\\d+-\\d+");
        Matcher matcher = pattern.matcher(contract.getOrderCode());
        String year = "";
        String contractId = "";

        if (matcher.find()) {
            String[] codes = matcher.group().split("-");
            if (codes.length < 2) {
                log.info("Invalid order code, can not be update");
                return contract.getOrderCode();
            }
            year = codes[0];
            contractId = codes[1];
        } else {
            log.info("Invalid order code, can not be update");
            return contract.getOrderCode();
        }

        Deal deal = selectDeal(contract);

        if (deal == null) {
            throw new IllegalStateException("Either Purchase or Sale is missing");
        }

        if (deal.getAddress() == null) {
            throw new IllegalStateException("Contact Address is missing");
        }

        if (deal.getMetaCompany() == null) {
            throw new IllegalStateException("Meta Company information is missing");
        }

        Long companyId = deal.getMetaCompany().getId();
        Company company =
                companyRepository.findById(companyId).orElseThrow(() -> new NoSuchElementException(
                        String.format("Company with ID %s was not found", companyId)));

        String productCategory = getProductCategoryLabel(deal);

        // String year = Year.now().toString().substring(2, 4);
        // String contractId = String.valueOf(contract.getId() - contractDiffId);

        log.info("Order Code updated");

        return formatOrderCode(company.getCode(), productCategory, year, contractId);
    }

    public String orderCodeGenerator(Contract contract, boolean keepYear) {
        int dashIndex = contract.getOrderCode().indexOf("-");
        String originalYear = contract.getOrderCode().substring(dashIndex - 2, dashIndex);
        String currentYear = Year.now().toString().substring(2, 4);
        String orderCodeFormatted = orderCodeGenerator(contract);
        if (keepYear) {
            orderCodeFormatted = orderCodeFormatted.replace(currentYear, originalYear);
        } // if

        return orderCodeFormatted;
    }

    private String formatOrderCode(String companyCode, String productCategory, String year,
                                   String contractId) {
        return String.format("%s%s%s-%s", companyCode.toUpperCase(), productCategory, year,
                contractId).trim();
    }

    private Deal selectDeal(Contract contract) {
        Deal deal;
        if (contract.getPurchase() != null) {
            deal = contract.getPurchase();
        } else {
            deal = contract.getSale();
        } // if
        return deal;
    }

    private String getProductCategoryLabel(Deal deal) {
        return deal.getProducts().stream().findFirst().map(DealProduct::getProduct)
                .map(Product::getProductCategory).map(ProductCategoryEnum::getLabel).orElseThrow(
                        () -> new IllegalStateException("Product category information is missing"));
    }

}
