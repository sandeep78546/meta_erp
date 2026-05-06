package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.threads.LogContractThread;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.*;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.*;
import uk.co.metaenterprices.api.infra.converter.DateUtils;
import uk.co.metaenterprices.api.infra.exception.ValidationException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ContractService {

    private final StageRepository stageRepository;
    private final CompanyRepository companyRepository;
    private final UserRepository userRepository;
    private final ContractRepository contractRepository;
    private final DealProductRepository dealProductRepository;
    private final ProductRepository productRepository;
    private final LogService logService;
    private final UserService userService;
    private final EntityManager em;
    private final EntityManagerFactory emf;
    private final FilesStorageServiceImpl storageService;
    private final UploadedFileRepository uploadedFileRepository;
    private final JsonComparatorService jsonComparatorService;
    private ResourceBundle messages;
    private CountryRepository countryRepository;
    private ApplicationContext applicationContext;
    private ApplicationEventPublisher eventPublisher;
    private ContractOrderCodeSequenceRepository contractOrderCodeSequenceRepository;
    private final FileNameValidationService fileNameValidationService;
    private final DealProductService dealProductService;
    private final UploadedFileService uploadedFileService;
    private final ContractAssociationService  contractAssociationService;
    private final PackingListService packingListService;
    private final OrderCodeService orderCodeService;

    private static final Logger log = LoggerFactory.getLogger(ContractService.class);

    public ContractService(StageRepository stageRepository, CompanyRepository companyRepository,
                           UserRepository userRepository, ContractRepository contractRepository,
                           DealProductRepository dealProductRepository, ProductRepository productRepository,
                           LogService logService, UserService userService, EntityManager em,
                           EntityManagerFactory emf, FilesStorageServiceImpl storageService,
                           UploadedFileRepository uploadedFileRepository,
                           JsonComparatorService jsonComparatorService, CountryRepository countryRepository,
                           ContractOrderCodeSequenceRepository contractOrderCodeSequenceRepository,
                           ApplicationContext applicationContext,
                           ApplicationEventPublisher eventPublisher,
                           FileNameValidationService fileNameValidationService, DealProductService dealProductService, UploadedFileService uploadedFileService, ContractAssociationService contractAssociationService, PackingListService packingListService, OrderCodeService orderCodeService) {
        this.stageRepository = stageRepository;
        this.companyRepository = companyRepository;
        this.userRepository = userRepository;
        this.contractRepository = contractRepository;
        this.dealProductRepository = dealProductRepository;
        this.productRepository = productRepository;
        this.logService = logService;
        this.userService = userService;
        this.em = em;
        this.emf = emf;
        this.storageService = storageService;
        this.uploadedFileRepository = uploadedFileRepository;
        this.jsonComparatorService = jsonComparatorService;
        this.countryRepository = countryRepository;
        this.contractOrderCodeSequenceRepository = contractOrderCodeSequenceRepository;
        this.dealProductService = dealProductService;
        this.uploadedFileService = uploadedFileService;
        this.contractAssociationService = contractAssociationService;
        this.packingListService = packingListService;
        this.orderCodeService = orderCodeService;
        this.messages = ResourceBundle.getBundle("messages");
        this.applicationContext = applicationContext;
        this.eventPublisher = eventPublisher;
        this.fileNameValidationService = fileNameValidationService;
    }

    public Stage setStage(Long id) {
        return stageRepository.getReferenceById(id);
    }

    @Transactional
    public Contract create(ContractCreateDto contractCreateDto, HttpServletRequest request)
            throws Exception {
        log.info("Converting Dto to Contract");
        Contract contract = new Contract(contractCreateDto);

        log.info("Getting contract products based on ContractTypeEnum");

        if (contract.getType().equals(ContractTypeEnum.BUY)) {
            contract.getPurchase().getProducts().forEach(pc -> pc
                    .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
        }

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            if (contract.getPurchase() != null) {
                contract.getPurchase().getProducts().forEach(pc -> pc
                        .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
            } else {
                throw new ValidationException(
                        messages.getString("{the_contract_has_no_purchase_products}"));
            }
            if (contract.getSale() != null) {
                contract.getSale().getProducts().forEach(pc -> pc
                        .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
            } /*
               * else { throw new
               * ValidationException(messages.getString("{the_contract_has_no_sale_products}")); }
               */
        }

        if (contract.getType().equals(ContractTypeEnum.SELL)) {
            if (contract.getSale() != null) {
                contract.getSale().getProducts().forEach(pc -> pc
                        .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
            }
        }

        log.info("About to persist new Contract");

        if (!dealProductService.hasValidDealProduct(contract)) {
            throw new ValidationException("Contract must have at least one Product.");
        }

        validatePackingLists(contract);

        if (contractAssociationService.validateContractAssociations(contract, contractCreateDto.sale())) {
            contractRepository.save(contract);
        }

        log.info("Contract persisted successfully");


        log.info("Generating Contract code");
        contract.setOrderCode(orderCodeService.orderCodeGenerator(contract));
        log.info("Contract code generated");

        setInitialStage(contract);

        User user = userService.findUserByToken(request);

        logService.register(ModuleEnum.CONTRACT, contract.getId(), user.getId(),
                LogActionEnum.CREATED, "");

        return contract;
    }



    private StringBuilder getProductSymbol(List<DealProduct> products) {
        StringBuilder sb = new StringBuilder();
        products.forEach(pid -> {
            String product = pid.getProduct().getSymbol();
            sb.append(product);
        });
        return sb;
    }

    public StringBuilder compare(ContractUpdateDto contractUpdateDto, Contract contract) {
        StringBuilder sb = new StringBuilder();

        if (contractUpdateDto.description() != null && !contractUpdateDto.description().isEmpty()
                && !contractUpdateDto.description().equals(contract.getDescription())) {
            sb.append(contract.getDescription()).append(" => ")
                    .append(contractUpdateDto.description()).append("\n");
        }

        if (contractUpdateDto.dueDate() != null && !contractUpdateDto.dueDate()
                .equals(contract.getDueDate().toEpochSecond(ZoneOffset.UTC))) {
            sb.append(contract.getDueDate()).append(" => ").append(contractUpdateDto.dueDate())
                    .append("\n");
        }

        if (contractUpdateDto.tags() != null && !contractUpdateDto.tags().isEmpty()) {

            contract.getTags().forEach(s -> {
                sb.append(s);
                if (s != null)
                    sb.append(", ");
            });

            sb.append(" => ");

            contractUpdateDto.tags().forEach(s -> {
                sb.append(s);
                if (s != null)
                    sb.append(", ");
            });

        }

        if (contractUpdateDto.type().equals(ContractTypeEnum.BUY)) {
            if (contractUpdateDto.purchase().getMetaCompany() != null && !contractUpdateDto
                    .purchase().getMetaCompany().equals(contract.getPurchase().getMetaCompany())) {
                var oldCompany = contract.getPurchase().getMetaCompany();
                var newCompany = companyRepository
                        .getReferenceById(contractUpdateDto.purchase().getMetaCompany().getId());

                sb.append(oldCompany.getName()).append(" => ").append(newCompany.getName());

            }
        }

        if (contractUpdateDto.type().equals(ContractTypeEnum.SELL)) {
            if (contractUpdateDto.sale().getMetaCompany() != null && !contractUpdateDto.sale()
                    .getMetaCompany().equals(contract.getSale().getMetaCompany())) {
                var oldCompany = contract.getSale().getMetaCompany();
                var newCompany = companyRepository
                        .getReferenceById(contractUpdateDto.sale().getMetaCompany().getId());

                sb.append(oldCompany.getName()).append(" => ").append(newCompany.getName());

            }
        }

        if (contractUpdateDto.type().equals(ContractTypeEnum.BUY_AND_SELL)) {
            if (contractUpdateDto.purchase().getMetaCompany() != null && !contractUpdateDto
                    .purchase().getMetaCompany().equals(contract.getPurchase().getMetaCompany())) {
                var oldCompany = contract.getPurchase().getMetaCompany();
                var newCompany = companyRepository
                        .getReferenceById(contractUpdateDto.purchase().getMetaCompany().getId());

                sb.append(oldCompany.getName()).append(" => ").append(newCompany.getName());

            }
        }

        if (contractUpdateDto.memberIds() != null && !contractUpdateDto.memberIds().isEmpty()) {
            List<Long> oldUsers = new ArrayList<>(contract.getMemberIds());
            List<Long> newUsers = new ArrayList<>(contractUpdateDto.memberIds());

            List<Long> intersect = new ArrayList<>();

            for (Long uId : newUsers) {
                if (newUsers.contains(uId)) {
                    intersect.add(uId);
                }
            }

            oldUsers.removeAll(intersect);
            if (!oldUsers.isEmpty()) {
                sb.append("REMOVED: ");

                for (Long uId : oldUsers) {
                    var user = userRepository.getReferenceById(uId);
                    sb.append(user.getDisplayName());
                    sb.append("\n");
                }
            }
        }

        if (contractUpdateDto.memberIds() != null && !contractUpdateDto.memberIds().isEmpty()) {
            List<Long> oldUsers = new ArrayList<>(contract.getMemberIds());
            List<Long> newUsers = new ArrayList<>(contractUpdateDto.memberIds());
            newUsers.removeAll(oldUsers);

            if (!newUsers.isEmpty()) {
                sb.append("ADDED: ");

                for (Long uId : newUsers) {
                    var user = userRepository.getReferenceById(uId);
                    sb.append(user.getDisplayName());
                    sb.append("\n");
                }
            }
        }

        return sb;
    }

    @Transactional
    public Contract updateStatus(Long contractId, ContractStatusEnum status,
            HttpServletRequest request) throws Exception {
        Contract contract = contractRepository.findById(contractId).orElseThrow(
                () -> new NoSuchElementException("Contract with ID " + contractId + " not found"));

        User user = userService.findUserByToken(request);

        if (status.equals(ContractStatusEnum.CANCELLED)) {

            cancel(contract);

            logService.register(ModuleEnum.CONTRACT, contract.getId(), user.getId(),
                    LogActionEnum.CANCELLED, "");

        } else {

            close(contract);

            logService.register(ModuleEnum.CONTRACT, contract.getId(), user.getId(),
                    LogActionEnum.CLOSED, "");
        }

        return contractRepository.save(contract);
    }

    private void cancel(Contract contract) {
        LocalDateTime now = LocalDateTime.now();
        checkContractStatus(contract);

        if (contract.getType().equals(ContractTypeEnum.BUY)) {
            List<Contract> associatedContracts = contractRepository
                    .findAllSellerContractByAssociatedContractId(contract.getId());
            if (!associatedContracts.isEmpty()) {
                throw new IllegalArgumentException(
                        "The contract has the following sale contracts associated: "
                                + associatedContracts.stream().map(Contract::getOrderCode)
                                        .collect(Collectors.joining(",")));
            }
        }

        if (!contract.getCancellationReason().isEmpty()) {
            updateContractDates(contract, ContractStatusEnum.CANCELLED, now);
            contract.setStatus(ContractStatusEnum.CANCELLED);
        } else {
            throw new IllegalArgumentException(
                    "Cannot cancel a contract without a cancellation reason");
        }

    }

    // Sem validação de data de pagamento
    private void close(Contract contract) throws Exception {
        log.info("Attempting to close contract {}", contract.getOrderCode());

        checkContractStatus(contract);

        if (contract.getType().equals(ContractTypeEnum.BUY)) {
            contractAssociationService.verifyPurchaseContractSaleAssociations(contract.getId());
        }

        updateContractDates(contract, ContractStatusEnum.CLOSED, LocalDateTime.now());
        contract.setStatus(ContractStatusEnum.CLOSED);

        log.info("Contract {} has been successfully closed.", contract.getOrderCode());
    }


    private static void checkContractStatus(Contract contract) {
        log.info("Check if contract has already been CANCELLED or FINISHED");
        if (!contract.getStatus().equals(ContractStatusEnum.OPEN)) {
            throw new IllegalArgumentException(
                    "The contract has already been " + contract.getStatus());
        }
    }

    private void updateContractDates(Contract contract, ContractStatusEnum status,
            LocalDateTime now) {
        if (status.equals(ContractStatusEnum.CANCELLED)) {
            contract.setCancellationDate(now);
        } else {
            contract.setCloseDate(now);
        }
    }



    public List<String> checkPendingContracts(Long contractId, Long productId) {

        return contractRepository.findContractsWithPendingAssociation(productId).stream()
                .filter(c -> c.getSale() != null && c.getSale().getProducts() != null)
                .filter(c -> !c.getId().equals(contractId))
                .filter(c -> contractId <= 0 || c.getId() < contractId)
                .filter(c -> c.getSale().getProducts().stream()
                        .anyMatch(product -> product.getAssociatedContractId() == null
                                && !product.getId().equals(productId)))
                .map(Contract::getOrderCode).collect(Collectors.toList());
    }


    public List<ContractDetailDto> listByStatus(String status) throws Exception {
        return contractRepository.findAllByStatus(ContractStatusEnum.valueOf(status)).stream()
                .map(ContractDetailDto::new).toList();
    }

    @Transactional
    public Contract update(Long id, ContractUpdateDto contractUpdateDto, HttpServletRequest request)
            throws Exception {
        ObjectMapper mapper = new ObjectMapper();

        Contract contract = contractRepository.getReferenceById(id);

        ContractLogDto oldContract = new ContractLogDto(contract);

        LogContractThread task = applicationContext.getBean(LogContractThread.class);
        task.setContractId(id);
        task.setLogActionEnum(LogActionEnum.UPDATED);
        task.setOldContract(mapper.writeValueAsString(oldContract));

        User user = userService.findUserByToken(request);

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            if (contract.getPurchase() != null) {
                contract.getPurchase().getProducts().forEach(pc -> pc
                        .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
            } else {
                throw new ValidationException(
                        messages.getString("{the_contract_has_no_purchase_products}"));
            }
            if (contract.getSale() != null) {
                contract.getSale().getProducts().forEach(pc -> pc
                        .setProduct(productRepository.getReferenceById(pc.getProduct().getId())));
            }
        }

        contract.updateInfo(contractUpdateDto);

        String oldOrderCode = contract.getOrderCode();
        contract.setOrderCode(orderCodeService.updateOrderCode(contract));
        String newOrderCode = contract.getOrderCode();

        if (contractUpdateDto.packingLists() != null
                && !contractUpdateDto.packingLists().isEmpty()) {
            for (PackingList pkl : contract.getPackingLists()) {
                pkl.setContract(contract);//(1/2)Needed to avoid Hibernate to set null to packingList_id before saving
                for (Pack p : pkl.getPacks()) {
                    p.setPackinglist(pkl);//(2/2)Needed to avoid Hibernate to set null to packingList_id before saving
                    p.setDealProduct(dealProductRepository.getReferenceById(p.getDealProduct().getId()));
                    p.setProduct(p.getDealProduct().getProduct());
                }
            }
        }

        validatePackingLists(contract);

        log.info("About to update Contract");
        em.merge(contract);
        // Publish order code changed event after merge
        if (oldOrderCode != null && newOrderCode != null && !oldOrderCode.equals(newOrderCode)) {
            eventPublisher.publishEvent(
                    new uk.co.metaenterprices.api.application.events.OrderCodeChangedEvent(
                            contract.getId(), oldOrderCode, newOrderCode));
        }
        log.info("Contract updated successfully");

        ContractLogDto contractLog = new ContractLogDto(contract);

        task.setNewContract(mapper.writeValueAsString(contractLog));
        task.setUser(user.getId());

        Thread thread1 = new Thread(task);
        thread1.start();

        return contract;
    }


    private void validatePackingLists(Contract contract) {
        if (contract.getPackingLists() != null && !contract.getPackingLists().isEmpty()) {
            String packingListError = packingListService.packingListValidationMessage(contract);

            // if (!packingListError.isBlank()) {
            // throw new ValidationException(packingListError);
            // }//if
        } // if
    }


    private void setPackingListSinvNumbers(Contract contract) {
        int sequence = 1;
        for (PackingList packingList : contract.getPackingLists()) {
            String sinvNumber = "SINV" + String.format("%04d", sequence++);
            packingList.setSinvNumber(sinvNumber);
        }
    }

    public void generateSalesInvoiceNumber(Contract contract, Company salesCompany) {
        if (contract.getSalesInvoiceNumber() == null) {
            LocalDateTime now = LocalDateTime.now();
            String year = String.valueOf(now.getYear()).substring(2);
            String lastInvoiceNumber = String.valueOf(salesCompany.getSalesInvoiceNumber());

            contract.setSalesInvoiceNumber(lastInvoiceNumber);

            contract.setProformaInvoiceNumberFormatted(
                    salesCompany.getCode() + "-PI" + year + "-" + lastInvoiceNumber);
            contract.setCommercialInvoiceNumberFormatted(
                    salesCompany.getCode() + "-CI" + year + "-" + lastInvoiceNumber);

            contract.setSalesInvoiceDate(now);
        }
    }

    public List<ContractListByCriteriaDetailDto> listByCriteria(ContractListCriteriaDto dto)
            throws Exception {
        LocalDateTime start = DateUtils.convertDateToLocalTime(dto.startDate());
        LocalDateTime end = DateUtils.convertDateToLocalTime(dto.endDate());

        return contractRepository
                .listByCriteria(dto.status(), start, end, dto.type(), dto.purchase(), dto.sale())
                .stream().map(ContractListByCriteriaDetailDto::new).toList();
    }


    public Stage setInitialStage(Contract contract) throws Exception {
        Stage initialStage = stageRepository.findByActiveTrueAndPositionEquals(0l).stream()
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Initial stage was not found"));

        log.info("Add Contract to first Stage");
        initialStage.getContracts().add(contract);
        em.merge(initialStage);
        log.info("Contract added to first Stage");

        return initialStage;
    }

    public List<Contract> findOfferAssociationCandidates(ContractTypeEnum type) throws Exception {
        log.info("Looking for open contracts of type {}", type);
        List<Contract> contracts =
                contractRepository.findOrderAssociationCandidates(ContractStatusEnum.OPEN, type);
        List<Contract> selectedContracts = new ArrayList<Contract>();
        log.info("Found {} contracts", contracts.size());
        for (Contract contract : contracts) {
            log.info("Checking if contract ID {} is already associated with an offer",
                    contract.getId());
            if (type.equals(ContractTypeEnum.BUY)) {
                if (contract.getSale() != null) {
                    log.info("Contract {} already has an associated sale", contract.getId());
                    continue;
                } // if
            } else {
                if (type.equals(ContractTypeEnum.SELL)) {
                    if (contract.getPurchase() != null) {
                        log.info("Contract {} already has an associated purchase",
                                contract.getId());
                        continue;
                    } // if
                } // if
            } // if

            log.info("Contract ID {} is good to go", contract.getId());
            selectedContracts.add(contract);
        } // for
        if (selectedContracts.isEmpty()) {
            log.warn("No candidates contracts found for association");
        } // if
        return selectedContracts;
    }


    public Contact getBuyerFromContract(Contract contract) {
        Contact buyer = null;

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            buyer = contract.getPurchase().getContact();
        } else if (contract.getType().equals(ContractTypeEnum.SELL)) {
            if (!contract.getAssociationStatus().equals(AssociationStatusEnum.PENDING)
                    && !contract.getAssociationStatus().equals(AssociationStatusEnum.NOT_APPLY)) {
                Long associatedContractId =
                        contract.getSale().getProducts().get(0).getAssociatedContractId();
                Contract associatedContract =
                        contractRepository.getReferenceById(associatedContractId);
                buyer = associatedContract.getPurchase().getContact();
            }
        }

        return buyer;
    }

    public Company getMetaCompanyFromContract(Contract contract) {
        if (contract == null) {
            throw new IllegalArgumentException("Contract must not be null.");
        }

        return switch (contract.getType()) {
            case BUY_AND_SELL -> getMetaCompanyFromPurchase(contract);
            case SELL -> {
                validateContractAssociationStatus(contract);
                yield getMetaCompanyFromSale(contract);
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported contract type: " + contract.getType());
        };
    }

    private Company getMetaCompanyFromPurchase(Contract contract) {
        if (contract.getPurchase() == null || contract.getPurchase().getMetaCompany() == null) {
            throw new IllegalStateException(
                    "Purchase or MetaCompany is not defined for this contract.");
        }
        return contract.getPurchase().getMetaCompany();
    }

    private void validateContractAssociationStatus(Contract contract) {
        if (AssociationStatusEnum.PENDING.equals(contract.getAssociationStatus())) {
            throw new IllegalStateException(
                    "This contract does not have an associated purchase contract.");
        }
    }

    private Company getMetaCompanyFromSale(Contract contract) {
        if (AssociationStatusEnum.NOT_APPLY.equals(contract.getAssociationStatus())) {
            return null; // Or handle this differently if necessary
        }

        if (contract.getSale() == null || contract.getSale().getProducts() == null
                || contract.getSale().getProducts().isEmpty()) {
            throw new IllegalStateException(
                    "Sale or associated products are not defined for this contract.");
        }

        Long associatedContractId =
                contract.getSale().getProducts().get(0).getAssociatedContractId();
        if (associatedContractId == null) {
            throw new IllegalStateException(
                    "No associated contract ID is defined for the sale product.");
        }

        Contract associatedContract = contractRepository.getReferenceById(associatedContractId);
        if (associatedContract == null || associatedContract.getPurchase() == null
                || associatedContract.getPurchase().getMetaCompany() == null) {
            throw new IllegalStateException(
                    "Associated contract or its purchase details are not found.");
        }

        return associatedContract.getPurchase().getMetaCompany();
    }

    public Country getCountryOfOrigin(Contract contract) {
        log.info("Starting process to get country of origin for contract "
                + contract.getOrderCode());
        if (contract.getType().equals(ContractTypeEnum.SELL)
                || contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {
            if (contract.getSale().getCountryOfOrigin() == null) {
                throw new ValidationException("The sale in the contract " + contract.getOrderCode()
                        + " is missing country of origin information");
            }
            return contract.getSale().getCountryOfOrigin();
        }

        log.warn("Could not find the country of origin. Returning an empty one.");
        return new Country();
    }


    public Long getLanguageIdFromContract(Contract contract) {
        if (contract.getType().equals(ContractTypeEnum.BUY)) {
            return contract.getPurchase().getContact().getLanguage().getId();
        } else {
            return contract.getSale().getContact().getLanguage().getId();
        }
    }

    public List<ProductBalance> listProductsRemainingBalance(Long purchaseContractId)
            throws Exception {
        log.info("Listing products balance for contract with ID {} ", purchaseContractId);

        Contract purchaContract = contractRepository.findById(purchaseContractId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Contract with ID " + purchaseContractId + " was not found."));

        if (purchaContract.getPurchase() == null
                || purchaContract.getPurchase().getProducts().isEmpty()) {
            throw new IllegalStateException("Purchase deal does not exist or is empty");
        } // if

        List<DealProduct> dealProducts = dealProductRepository
                .listDealProductsAssociatedWithPurchaseContract(purchaseContractId);

        Map<Product, Double> differences =
                dealProductService.dealProductsComparison(purchaContract.getPurchase().getProducts(), dealProducts);

        List<ProductBalance> balances = new ArrayList<>();

        if (!differences.isEmpty()) {
            return mapToProductBalanceList(differences);
        } else {
            return new ArrayList<ProductBalance>();
        } // if
    }


    public List<ProductBalance> mapToProductBalanceList(Map<Product, Double> differences) {
        return differences.entrySet().stream()
                .map(entry -> new ProductBalance(entry.getKey().getId(), entry.getKey().getName(),
                        new BigDecimal(entry.getValue()).setScale(3, RoundingMode.UP),
                        entry.getKey().getUOM()))
                .collect(Collectors.toList());
    }


}
