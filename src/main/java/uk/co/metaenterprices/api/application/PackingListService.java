package uk.co.metaenterprices.api.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.DealProduct;
import uk.co.metaenterprices.api.domain.Pack;
import uk.co.metaenterprices.api.domain.PackingList;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PackingListService {

    private final DealProductService  dealProductService;

    private static final Logger log = LoggerFactory.getLogger(PackingListService.class);

    public PackingListService(DealProductService dealProductService) {
        this.dealProductService = dealProductService;
    }

    public String packingListValidationMessage(Contract contract) {
        if (contract == null) {
            log.error("The contract is null.");
            return "The provided contract is invalid.";
        }

        if (contract.getPackingLists() == null || contract.getPackingLists().isEmpty()) {
            log.error("The PackingLists is missing or empty for contract: {}.",
                    contract.getOrderCode());
            return "The PackingLists data is missing or not provided for contract: "
                    + contract.getOrderCode() + ".";
        }

        if (contract.getSale() == null) {
            log.error("The Sale data is missing for contract: {}.", contract.getOrderCode());
            return "The sale details are missing in the contract: " + contract.getOrderCode() + ".";
        }

        if (contract.getSale().getProducts() == null
                || contract.getSale().getProducts().isEmpty()) {
            log.error("The list of products is missing or empty in Sale for contract: {}.",
                    contract.getOrderCode());
            return "No products are associated with the sale in this contract: "
                    + contract.getOrderCode() + ".";
        }

        // Calculate the net weight map by product ID
        Map<Long, Double> productsMap = calculateNetWeightByProductId(contract.getPackingLists());

        if (productsMap == null || productsMap.isEmpty()) {
            log.error(
                    "Unable to calculate the net weight of products. PackingLists may be empty for contract: {}.",
                    contract.getOrderCode());
            return "Error calculating the net weight of the products. Please check the PackingLists data for contract: "
                    + contract.getOrderCode() + ".";
        }

        // Validate each product in the sale

        List<DealProduct> groupedDealProducts = dealProductService.groupByProductId(contract.getSale().getProducts());
        for (DealProduct dealProduct : groupedDealProducts) {
            if (dealProduct == null) {
                log.error("A DealProduct is null for contract: {}.", contract.getOrderCode());
                return "One of the products associated with the contract: "
                        + contract.getOrderCode() + " is invalid.";
            }

            if (dealProduct.getProduct() == null) {
                log.error("The product data is missing for a DealProduct in contract: {}.",
                        contract.getOrderCode());
                return "Details of a product associated with the contract: "
                        + contract.getOrderCode() + " are missing.";
            }

            Long productId = dealProduct.getProduct().getId();
            String productName = dealProduct.getProduct().getName();
            if (productId == null) {
                log.error("The product ID is missing for product: {} in contract: {}.", productName,
                        contract.getOrderCode());
                return "The product '" + productName
                        + "' is missing a valid identifier in contract: " + contract.getOrderCode()
                        + ".";
            }

            if (!productsMap.containsKey(productId)) {
                log.warn("Product '{}' is not found in the PackingLists for contract: {}.",
                        productName, contract.getOrderCode());
                return "The product '" + productName
                        + "' is not found in the PackingLists for contract: "
                        + contract.getOrderCode() + ".";
            }

            Double netWeight = dealProduct.getNetWeight();
            if (netWeight == null) {
                log.error("Net weight is not defined for product: {} in contract: {}.", productName,
                        contract.getOrderCode());
                return "The net weight of the product '" + productName
                        + "' is not defined in contract: " + contract.getOrderCode() + ".";
            }

            BigDecimal totalPackWeight = BigDecimal.valueOf(productsMap.get(productId)).setScale(3,
                    RoundingMode.HALF_UP);

            BigDecimal productNetWeight =
                    BigDecimal.valueOf(netWeight).setScale(3, RoundingMode.HALF_UP);

            if (totalPackWeight.compareTo(productNetWeight) > 0) {
                log.error(
                        "The total weight of the packages ({}) exceeds the allowed weight ({}) for product: '{}' in contract: {}.",
                        totalPackWeight, productNetWeight, productName, contract.getOrderCode());
                return "The total weight of the packages (" + totalPackWeight
                        + " kg) exceeds the allowed weight (" + productNetWeight
                        + " kg) for the product: '" + productName + "' in contract: "
                        + contract.getOrderCode() + ".";
            }
        }

        // If everything is validated
        log.info("PackingList validation successfully completed for contract: {}.",
                contract.getOrderCode());
        return "";
    }

    public Map<Long, Double> calculateNetWeightByProductId(List<PackingList> packingLists) {
        Map<Long, Double> netWeightMap = new HashMap<>();

        for (PackingList packingList : packingLists) {
            for (Pack pack : packingList.getPacks()) {
                if (pack.getProduct() != null) {
                    Long productId = pack.getProduct().getId();
                    Double netWeight = pack.getNetWeight();

                    netWeightMap.merge(productId, netWeight, Double::sum);
                } // if
            } // for
        } // for

        return netWeightMap;
    }
}