package uk.co.metaenterprices.api.application;

import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.DealProduct;
import uk.co.metaenterprices.api.domain.Product;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class DealProductService {

    public List<DealProduct> groupByProductId(List<DealProduct> dealProducts) {
        return dealProducts.stream().collect(Collectors.groupingBy(dp -> dp.getProduct().getId(),
                Collectors.reducing(null, (dp1, dp2) -> {
                    if (dp1 == null)
                        return dp2; // Initialize the accumulator
                    dp1.setNetWeight((dp1.getNetWeight() == null ? 0 : dp1.getNetWeight())
                            + (dp2.getNetWeight() == null ? 0 : dp2.getNetWeight()));
                    return dp1;
                }))).values().stream().filter(Objects::nonNull).collect(Collectors.toList());
    }


    public Map<Product, Double> dealProductsComparison(List<DealProduct> purchase,
                                                       List<DealProduct> sale) {
        Map<Product, Double> saleQuantityMap =
                sale.stream().collect(Collectors.groupingBy(DealProduct::getProduct,
                        Collectors.summingDouble(DealProduct::getQuantity)));

        Map<Product, Double> purchaseQuantityMap =
                purchase.stream().collect(Collectors.groupingBy(DealProduct::getProduct,
                        Collectors.summingDouble(DealProduct::getQuantity)));

        Map<Product, Double> differences = new HashMap<>();

        for (Map.Entry<Product, Double> purchaseEntry : purchaseQuantityMap.entrySet()) {
            Product product = purchaseEntry.getKey();
            Double purchaseQuantity = purchaseEntry.getValue();
            Double saleQuantity = saleQuantityMap.getOrDefault(product, 0.0);

            if (!purchaseQuantity.equals(saleQuantity)) {
                double difference = purchaseQuantity - saleQuantity;
                differences.put(product, difference);
            } // if
        } // for

        return differences;
    }

    public boolean hasValidDealProduct(Contract contract) {
        switch (contract.getType()) {
            case BUY:
                return contract.getPurchase() != null
                        && !contract.getPurchase().getProducts().isEmpty();
            case SELL:
                return contract.getSale() != null && !contract.getSale().getProducts().isEmpty();
            case BUY_AND_SELL:
                return (contract.getPurchase() != null
                        && !contract.getPurchase().getProducts().isEmpty())
                        && (contract.getSale() != null
                        && !contract.getSale().getProducts().isEmpty());
            default:
                return false;
        }
    }

}
