package uk.co.metaenterprices.api.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.DealProduct;
import uk.co.metaenterprices.api.domain.Product;
import uk.co.metaenterprices.api.domain.dto.AssociatedContractDto;
import uk.co.metaenterprices.api.domain.dto.ContractAssociatedDto;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.DealProductRepository;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContractAssociationService {

    private final ContractRepository contractRepository;
    private final DealProductRepository dealProductRepository;
    private final DealProductService dealProductService;

    private Contract contractToBeAssociated;

    private static final Logger log = LoggerFactory.getLogger(ContractAssociationService.class);

    public ContractAssociationService(ContractRepository contractRepository, DealProductRepository dealProductRepository, DealProductService dealProductService) {
        this.contractRepository = contractRepository;
        this.dealProductRepository = dealProductRepository;
        this.dealProductService = dealProductService;
    }

    public void verifyPurchaseContractSaleAssociations(Long purchaseContractId) throws Exception {
        log.info("Checking if purchase contract with ID {} can be closed.", purchaseContractId);

        Contract purchaContract = contractRepository.findById(purchaseContractId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Contract with ID " + purchaseContractId + " was not found."));

        if (purchaContract.getPurchase() == null
                || purchaContract.getPurchase().getProducts().isEmpty()) {
            throw new IllegalStateException("Purchase deal does not exist or is empty");
        } // if

        List<DealProduct> dealProducts =
                dealProductRepository.listDealProductsAssociatedWithPurchaseContract(purchaseContractId);

        Map<Product, Double> differences =
                dealProductService.dealProductsComparison(purchaContract.getPurchase().getProducts(), dealProducts);

        if (!differences.isEmpty()) {
            StringBuilder message = new StringBuilder();
            message.append("Contract cannot be closed. Products not yet sold:").append("\n")
                    .append(formatDifferences(differences));
            log.info("Contract code {} cannot be closed. Products not yet sold: {}",
                    purchaContract.getOrderCode(), message.toString());

            throw new IllegalStateException(message.toString());
        } // if
    }

    public String formatDifferences(Map<Product, Double> differences) {
        StringBuilder result = new StringBuilder();

        for (Map.Entry<Product, Double> entry : differences.entrySet()) {
            Product product = entry.getKey();
            Double difference = entry.getValue();

            result.append(product.getName()).append(": ").append(difference).append("\n");
        } // for

        return result.toString();
    }

    public AssociationStatusEnum getAssociationStatus(Contract contract) {
        if (!contract.getType().equals(ContractTypeEnum.SELL)) {
            return AssociationStatusEnum.NOT_APPLY;
        } // if

        if (contract.getSale() == null || contract.getSale().getProducts() == null) {
            return AssociationStatusEnum.PENDING;
        } // if

        int totalProducts = contract.getSale().getProducts().size();
        long totalAssociatedProducts = contract.getSale().getProducts().stream()
                .filter(dp -> dp.getAssociatedContractId() != null).count();

        if (totalProducts == totalAssociatedProducts) {
            return AssociationStatusEnum.COMPLETE;
        } else {
            if (totalAssociatedProducts == 0) {
                return AssociationStatusEnum.PENDING;
            } else {
                return AssociationStatusEnum.PARTIAL;
            }
        }
    }

    public List<ContractAssociatedDto> listContractsForAssociation(Long productId) {

        log.info("Starting listing contracts for association");

        /* TO EXCLUDE CONTRACTS IN DRAFT, STAGE ID = 6L */
        Long stageId = 6L;

        // Parte 1: Consulta ao repositório
        List<Contract> purchaseContracts = contractRepository
                .findAllPurchaseContractNotInDraftByDealProductId(productId, stageId);

        // Parte 2: Mapeamento para DTOStage initialStage =
        // stageRepository.findByActiveTrueAndPositionEquals(0l)
        // .stream().findFirst()
        // .orElseThrow(() -> new NoSuchElementException("Initial stage was not found"));
        List<ContractAssociatedDto> contracts = purchaseContracts.stream()
                .map(ContractAssociatedDto::new).collect(Collectors.toList());

        if (contracts.isEmpty()) {
            throw new NoSuchElementException("No contract found for association");
        } // if

        log.info("Finishing listing contracts for association");
        return contracts;

    }

    public void associateContractToDealProduct(Long dealProductId, Long purchaseContractId)
            throws Exception {
        log.info(" = = = Starting to associate contract {} to deal product {} = = = ",
                purchaseContractId, dealProductId);

        log.info("Looking for DealProduct {}", dealProductId);
        DealProduct dealProduct = dealProductRepository.findById(dealProductId).orElseThrow(
                () -> new NoSuchElementException("No DealProduct found with ID " + dealProductId));
        log.info("DealProduct {} found", dealProductId);

        log.info("Looking for Contract {}", purchaseContractId);
        Contract contract = contractRepository.findById(purchaseContractId)
                .orElseThrow(() -> new NoSuchElementException(
                        "No Contract found with ID " + purchaseContractId));
        log.info("Contract {} found", purchaseContractId);

        dealProduct.setAssociatedContractId(purchaseContractId);
        dealProduct.setContractOrderCode(contract.getOrderCode());

        log.info("= = = Finished association of contract {} to deal product {} = = = ",
                purchaseContractId, dealProductId);
    }

    public List<AssociatedContractDto> listAssociatedContractsOrderCode(Long saleContractId)
            throws Exception {

        Set<AssociatedContractDto> associatedContracts = new HashSet<>();
        List<Long> contractIdList = listAssociatedContractsIds(saleContractId);

        for (Long contractId : contractIdList) {
            associatedContracts.add(new AssociatedContractDto(contractRepository
                    .findById(contractId).orElseThrow(() -> new NoSuchElementException(
                            "No Contract found with ID " + contractId))));
        } // for

        return associatedContracts.stream().collect(Collectors.toList());
    }

    public List<Long> listAssociatedContractsIds(Long saleContractId) throws Exception {
        log.info("Starting listing associated contracts IDs");

        Contract contract = contractRepository.findById(saleContractId).orElseThrow(
                () -> new NoSuchElementException("No Contract found with ID " + saleContractId));

        validateSaleProducts(contract);

        return contract.getSale().getProducts().stream()
                .filter(dp -> dp.getAssociatedContractId() != null)
                .map(dp -> dp.getAssociatedContractId()).collect(Collectors.toList());
    }

    public boolean validateContractAssociations(Contract contract, Deal sale) throws Exception {
        log.info(" = Initiating association validation process = ");

        log.info("Checking contract type");
        if (!contract.getType().equals(ContractTypeEnum.SELL)) {
            return true;
        } // if

        log.info("Validating sales products");
        validateSaleProducts(contract);

        log.info("Looking for associations to be validated");
        sale.getProducts().stream().filter(dp -> dp.getAssociatedContractId() != null)
                .forEach(dp -> {
                    try {
                        contractToBeAssociated = contractRepository
                                .findById(dp.getAssociatedContractId())
                                .orElseThrow(() -> new NoSuchElementException(String.format(
                                        "Contract with ID %s was NOT found to be associated",
                                        dp.getAssociatedContractId())));
                        if (!contractToBeAssociated.getStatus().equals(ContractStatusEnum.OPEN)) {
                            new IllegalArgumentException(String.format(
                                    "Contract %s IS NOT open and cannot be associated",
                                    contractToBeAssociated.getOrderCode()));
                        } // if
                        validateAssociation(dp, contractToBeAssociated);
                    } catch (IllegalArgumentException e) {
                        throw new IllegalArgumentException(e);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    } // try
                });

        log.info(" = Finishing association validation process = ");
        return true;

    }

    public void validateAssociation(DealProduct dealProduct, Contract contract) throws Exception {

        log.info("Checking if the product {} exists in both Deal and Contract",
                dealProduct.getProduct().getId());
        boolean productExists = contract.getPurchase().getProducts().stream()
                .anyMatch(dp -> dp.getProduct().equals(dealProduct.getProduct()));

        if (!productExists) {
            throw new IllegalArgumentException(String.format(
                    "Cannot associate: Contract %s does NOT HAVE the product %s found in Deal %s",
                    contract.getOrderCode(), dealProduct.getProduct().getId(),
                    dealProduct.getId()));
        } // if

        boolean hasBalance = hasBalance(dealProduct, contract);

        if (!hasBalance) {
            throw new IllegalArgumentException(String.format(
                    "Cannot associate: Contract %s does NOT HAVE the product amount needed",
                    contract.getOrderCode()));
        } // if
    }

    public boolean hasBalance(DealProduct dealProduct, Contract contract) throws Exception {
        double reservedAmount = reservedAmount(dealProduct, contract);
        log.info("Reserved amount {}", reservedAmount);

        log.info("Checking if the product {} exists in the necessary amount",
                dealProduct.getProduct().getId());

        double totalQuantity = contract.getPurchase().getProducts().stream()
                .filter(dp -> dp.getProduct().equals(dealProduct.getProduct())).findFirst().get()
                .getQuantity();

        log.info("Total quantity from Purchase {}", totalQuantity);
        log.info("Deal Product quantity {}", dealProduct.getQuantity());

        return totalQuantity >= (dealProduct.getQuantity() + reservedAmount);
    }

    public double reservedAmount(DealProduct dealProduct, Contract contract) throws Exception {
        log.info("Inspecting contract previous active associations");
        log.info("Contract ID: " + contract.getId());
        log.info("Product ID: " + dealProduct.getProduct().getId());

        List<DealProduct> dealProducts =
                dealProductRepository.listDealProductsAssociated(contract.getId());
        dealProducts = dealProducts.stream()
                .filter(dp -> dp.getProduct().getId().equals(dealProduct.getProduct().getId()))
                .toList();
        if (dealProduct.getId() != null) {
            // Removes self DealProduct association in the case of a contract update
            dealProducts = dealProducts.stream()
                    .filter(dp -> !dp.getId().equals(dealProduct.getId())).toList();
        } // if
        log.info("Previous active associations inspected");
        log.info("Previous associations: " + dealProducts.size());

        return dealProducts.stream().mapToDouble(q -> q.getQuantity()).sum();
    }

    private void validateSaleProducts(Contract contract) throws Exception {
        if (contract.getSale() == null) {
            throw new IllegalArgumentException(String.format(
                    "Contract % does NOT HAVE a Deal of type SALE", contract.getOrderCode()));
        } // if

        if (contract.getSale().getProducts() == null) {
            throw new IllegalArgumentException(String.format(
                    "Contract % does NOT HAVE Products in its SALE Deal", contract.getOrderCode()));
        } // if
    }


}
