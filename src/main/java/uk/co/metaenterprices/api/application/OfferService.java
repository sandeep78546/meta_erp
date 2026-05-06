package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.OfferDto;
import uk.co.metaenterprices.api.domain.enumarated.*;
import uk.co.metaenterprices.api.domain.repository.*;
import uk.co.metaenterprices.api.infra.exception.FileNameValidationException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;
import uk.co.metaenterprices.api.infra.security.token.TokenService;
import uk.co.metaenterprices.api.presentation.rest.OfferController;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class OfferService {

    private final OfferRepository offerRepository;
    private final EntityManager entityManager;
    private final ContractRepository contractRepository;
    private final UploadedFileRepository uploadedFileRepository;
    private final ContractService contractService;
    private final UserRepository userRepository;
    private final TokenService tokenService;
    private final StageService stageService;
    private final ProcessDocumentService processDocumentService;
    private final TemplateRepository templateRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;
    private final FileNameValidationService fileNameValidationService;
    private final OrderCodeService orderCodeService;

    static final Logger log = LoggerFactory.getLogger(OfferService.class);
    private final CompanyRepository companyRepository;

    public OfferService(OfferRepository offerRepository, EntityManager entityManager,
                        ContractRepository contractRepository, UploadedFileRepository uploadedFileRepository,
                        ContractService contractService, UserRepository userRepository,
                        TokenService tokenService, StageService stageService,
                        ProcessDocumentService processDocumentService, TemplateRepository templateRepository,
                        UserService userService, LogService logService,
                        JsonComparatorService jsonComparatorService, CompanyRepository companyRepository,
                        FileNameValidationService fileNameValidationService, OrderCodeService orderCodeService) {
        this.offerRepository = offerRepository;
        this.entityManager = entityManager;
        this.contractRepository = contractRepository;
        this.uploadedFileRepository = uploadedFileRepository;
        this.contractService = contractService;
        this.userRepository = userRepository;
        this.tokenService = tokenService;
        this.stageService = stageService;
        this.processDocumentService = processDocumentService;
        this.templateRepository = templateRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.companyRepository = companyRepository;
        this.fileNameValidationService = fileNameValidationService;
        this.orderCodeService = orderCodeService;
    }


    public Offer findById(Long id) throws Exception {
        log.info("Looking for Offer with ID {}", id);
        return offerRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NoSuchElementException("Offer not found"));
    }


    public List<Offer> findAll() throws Exception {
        log.info("Find all offers");
        return offerRepository.findAllByActiveTrue();
    }

    @Transactional
    public Offer create(OfferDto offerDto, HttpServletRequest request) throws Exception {
        log.info("About to create Offer");

        User user = userService.findUserByToken(request);

        Offer offer = new Offer(offerDto);
        offer = save(offer, request);

        // Log the creation action
        logService.register(ModuleEnum.OFFER, offer.getId(), user.getId(), LogActionEnum.CREATED);
        return offer;
    }

    @Transactional
    public Offer save(Offer offer, HttpServletRequest request) throws Exception {
        log.info("About to persist Offer");
        offerRepository.save(offer);

        Company company;

        if (offer.getType().equals(OfferTypeEnum.BUY)) {
            company = companyRepository
                    .getReferenceById(offer.getPurchase().getMetaCompany().getId());
            offer.getPurchase().setMetaCompany(company);
        }

        if (offer.getType().equals(OfferTypeEnum.SELL)) {
            company = companyRepository.getReferenceById(offer.getSale().getMetaCompany().getId());
            offer.getSale().setMetaCompany(company);
        }



        if (offer.getOrderCode() == null) {
            offer.setOrderCode(generateOrderCode(offer));
            offerRepository.save(offer);
        } // if

        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.OFFER,
                offer.getLanguageId());
        processDocumentService.process(template, offer, request);
        log.info("Offer persisted");

        return offer;
    }

    @Transactional
    public void delete(Long id) {
        Offer offer = offerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No Offer found with ID: " + id));

        offer.setActive(false); // Assuming 'active' is the field indicating if the Offer is
                                // deleted.
        offerRepository.save(offer);
        log.info("Soft deleted Offer with ID: {}", id);
    }


    @Transactional
    public OfferDto update(OfferDto offerDto, HttpServletRequest request) throws Exception {
        log.info("About to update Offer");

        Offer offer = offerRepository.findById(offerDto.id())
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("Offer with ID %s was NOT found", offerDto.id())));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        OfferDto oldOfferDto = new OfferDto(offer);
        String oldJson = mapper.writeValueAsString(oldOfferDto);
        String newJson = mapper.writeValueAsString(offerDto);

        logService.register(ModuleEnum.OFFER, offer.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson, ModuleEnum.OFFER.toString())
                        .toString());

        offer.updateInfo(offerDto);

        merge(offer);

        Template template = templateRepository.findByTypeAndLanguageId(TemplateTypeEnum.OFFER,
                offer.getLanguageId());
        processDocumentService.process(template, offer, request);

        log.info("Offer was updated");

        return new OfferDto(offer);
    }


    @Transactional
    public void merge(Offer offer) throws Exception {
        log.info("About to merge Offer");

        entityManager.merge(offer);

        log.info("Offer was merged");
    }

    @Transactional
    public Contract promoteToContract(Long offerId, HttpServletRequest request) throws Exception {
        Offer offer =
                offerRepository.findById(offerId).orElseThrow(() -> new NoSuchElementException(
                        String.format("Offer with ID %s was NOT found", offerId)));

        if (offer.getStatus() != null && !offer.getStatus().equals(OfferStatusEnum.OPEN)) {
            throw new IllegalArgumentException(
                    String.format("Offer with ID %s cannot be accepted because it has a %s status",
                            offerId, offer.getStatus()));
        } // if
        entityManager.detach(offer);
        Contract contract = new Contract();
        contract = setContractProperties(offer, contract);
        contract = contractRepository.save(contract);

        contract.setOrderCode(orderCodeService.orderCodeGenerator(contract));

        Stage stage = contractService.setInitialStage(contract);
        contract.setStageContractId(stage.getId());

        if (contract.getPurchase() != null) {
            contract.getPurchase().setOffer(offer);
        } else {
            contract.getSale().setOffer(offer);
        } // IF

        offer.setStatus(OfferStatusEnum.ACCEPTED);
        offer.setContractIdWhenPromoted(contract.getId());
        offer.setContractOrderCodeWhenPromoted(contract.getOrderCode());
        offer.setCloseDate(LocalDateTime.now());

        save(offer, request);

        return contract;
    }


    private Contract setContractProperties(Offer offer, Contract contract) {
        ModelMapper mapper = new ModelMapper();
        contract = mapper.map(offer, Contract.class);
        contract.setStageContractId(1l);
        contract.setVersion(0l);
        contract.setId(null);
        contract.setGeneratedFiles(null);
        contract.setUploadedFiles(null);
        contract.setDueDate(LocalDateTime.now());

        if (contract.getPurchase() != null) {
            entityManager.detach(contract.getPurchase());
            contract.getPurchase()
                    .setProducts(cleanUpDealProductId(contract.getPurchase().getProducts()));
            contract.getPurchase().setId(null);
        }
        if (contract.getSale() != null) {
            entityManager.detach(contract.getSale());
            contract.getSale().setProducts(cleanUpDealProductId(contract.getSale().getProducts()));
            contract.getSale().setId(null);
        }

        return contract;
    }


    private Contract setContractDeal(Offer offer, Contract contract) {
        ModelMapper mapper = new ModelMapper();

        if (offer.getPurchase() != null) {
            Deal deal = mapper.map(offer.getPurchase(), Deal.class);
            entityManager.detach(deal);
            deal.setProducts(cleanUpDealProductId(deal.getProducts()));
            deal.setId(null);
            deal.setOffer(offer);
            contract.setPurchase(deal);
        }

        if (offer.getSale() != null) {
            Deal deal = mapper.map(offer.getSale(), Deal.class);
            entityManager.detach(deal);
            deal.setProducts(cleanUpDealProductId(deal.getProducts()));
            deal.setId(null);
            deal.setOffer(offer);
            contract.setSale(deal);
        }

        contract.setType(ContractTypeEnum.BUY_AND_SELL);

        return contract;
    }

    private List<DealProduct> cleanUpDealProductId(List<DealProduct> products) {
        products.stream().forEach(p -> p.setId(null));
        return products;
    }

    @Transactional
    public void cancel(Long offerId) throws Exception {
        log.info("Starting process to cancel offer with id {}", offerId);
        Offer offer = findOpenOffer(offerId);
        log.info("Offer to be cancelled was found");

        offer.setStatus(OfferStatusEnum.CANCELLED);
        offer.setCancellationDate(LocalDateTime.now());

        offerRepository.save(offer);
        log.info("Finishing process to cancel offer with id {}", offerId);
    }


    public List<Contract> findOfferAssociationCandidates(Long offerId, HttpServletRequest request)
            throws Exception {
        log.info("=== Starting search for candidate contracts for association with offer {} ===",
                offerId);

        Offer offer = findOpenOffer(offerId);

        ContractTypeEnum type;
        if (offer.getType().equals(OfferTypeEnum.BUY)) {
            type = ContractTypeEnum.SELL;
        } else {
            type = ContractTypeEnum.BUY;
        } // if

        log.info("Looking for contracts in database");
        List<Contract> contracts = contractService.findOfferAssociationCandidates(type);

        contracts = contractsWithAtLeastOneOfTheOfferProducts(contracts, offer);

        contracts = removeContractsWithoutPermission(contracts, request);

        contracts = findContractsInFirstStage(contracts);

        return contracts;
    }

    private List<Contract> contractsWithAtLeastOneOfTheOfferProducts(List<Contract> contracts,
            Offer offer) {
        log.info(
                "Checking if there is a product match between Offer {} and the {} contracts on the list",
                offer.getOrderCode(), contracts.size());

        List<Contract> result = new ArrayList<>();
        Deal contractDeal = null;
        Deal offerDeal = null;
        Contract contractSelected = new Contract();


        try {
            for (Contract contract : contracts) {
                contractSelected = contract;
                log.info("Checking if there is a product match between Offer {} and Contract {}",
                        offer.getOrderCode(), contractSelected.getOrderCode());

                if (contract.getType().equals(ContractTypeEnum.BUY)) {
                    contractDeal = contract.getPurchase();
                    offerDeal = offer.getSale();
                } else {
                    contractDeal = contract.getSale();
                    offerDeal = offer.getPurchase();
                } // if

                if (haveCommonProducts(contractDeal.getProducts(), offerDeal.getProducts())) {
                    result.add(contract);
                } // if

            } // for
            return result;
        } catch (Exception e) {
            log.error("Error matching Offer {} and Contract {} products: {}", offer.getOrderCode(),
                    contractSelected.getOrderCode(), e.getMessage());
            return new ArrayList<Contract>();
        } // try
    }

    public static boolean haveCommonProducts(List<DealProduct> list1, List<DealProduct> list2) {
        for (DealProduct dealProduct1 : list1) {
            Product product1 = dealProduct1.getProduct();

            for (DealProduct dealProduct2 : list2) {
                Product product2 = dealProduct2.getProduct();

                if (product1 != null && product2 != null
                        && Objects.equals(product1.getId(), product2.getId())) {
                    return true;
                } // if
            } // for

        } // for

        return false;
    }

    private List<Contract> findContractsInFirstStage(List<Contract> contracts) throws Exception {
        log.info("Filtering only contracts in the first stage");

        return contracts.stream().filter(c -> {
            try {
                return stageService.isInFirstStage(c);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toList());

    }

    private List<Contract> removeContractsWithoutPermission(List<Contract> contracts,
            HttpServletRequest request) throws Exception {
        log.info("Removing not permitted contracts");

        String tokenJWT = tokenService.retrieveToken(request);
        String subject = tokenService.getSubject(tokenJWT);
        User user = userRepository.findUserByUsername(subject);
        log.info("User to be used to check permissions: {} - {}", user.getId(),
                user.getDisplayName());

        List<Long> userCompanies = new ArrayList<>();
        List<Contract> contractsAllowed = new ArrayList<>();

        for (Contract c : contracts) {
            log.info("Checking permissions for contract ID {}", c.getId());
            for (Permission p : user.getPermissions()) {
                for (Access a : p.getAccessGroup().getAccessList()) {
                    if (a.getModule().equals(ModuleEnum.CONTRACT)
                            && a.getAccessType().equals(AccessTypeEnum.FULL)) {
                        userCompanies.add(p.getCompany().getId());
                    } // if
                } // for
            } // for

            if (userCompanies.containsAll(c.getMetaCompaniesIds())) {
                contractsAllowed.add(c);
                log.info("Contract ID {} is permitted", c.getId());
            } // if
        } // for

        return contractsAllowed;

    }

    public Offer findOpenOffer(Long offerId) throws Exception {
        Offer offer =
                offerRepository.findById(offerId).orElseThrow(() -> new NoSuchElementException(
                        String.format("Offer with ID %s was NOT found", offerId)));

        if (offer.getStatus() != null && offer.getStatus().equals(OfferStatusEnum.ACCEPTED)) {
            throw new IllegalArgumentException(
                    String.format("Offer with ID %s was already accepted", offerId));
        } // if
        if (offer.getStatus() != null && offer.getStatus().equals(OfferStatusEnum.CANCELLED)) {
            throw new IllegalArgumentException(
                    String.format("Offer with ID %s was already cancelled", offerId));
        } // if
        return offer;
    }

    // TODO: Create a FileUtil class to hold ALL THESE methods below copied from ContractService
    private void saveFile(String directoryName, String fileName, MultipartFile multipartFile)
            throws IOException {
        Path filePath = Paths.get(directoryName, fileName);
        Files.write(filePath, multipartFile.getBytes());
    }

    public FileResponseMessage uploadFileToOffer(MultipartFile file, Long offerId) {
        try {
            Offer offer = offerRepository.findById(offerId).orElseThrow(
                    () -> new NoSuchElementException("No Offer found with ID " + offerId));
            String directoryName = createDirectory(offer.getOrderCode());
            String fileName = constructFileName(file.getOriginalFilename(), offer.getOrderCode());
            UploadedFile uploadedFile = new UploadedFile();
            uploadedFile.setOffer(offer);
            uploadedFile.setFileName(fileName);
            uploadedFile
                    .setUrl(MvcUriComponentsBuilder
                            .fromMethodName(OfferController.class, "downloadFileFromDisk",
                                    offer.getId(), uploadedFile.getId(), null)
                            .build().toUriString());
            offer.getUploadedFiles().add(uploadedFile);
            entityManager.merge(offer);
            saveFile(directoryName, fileName, file);
            return new FileResponseMessage("Uploaded the file successfully: " + fileName);
        } catch (NoSuchElementException e) {
            return new FileResponseMessage("Offer not found with ID: " + offerId);
        } catch (IOException e) {
            return new FileResponseMessage("Could not save the file: " + file.getOriginalFilename()
                    + ". Error: " + e.getMessage());
        } catch (Exception e) {
            return new FileResponseMessage("Unexpected error occurred while uploading the file: "
                    + file.getOriginalFilename() + ". Error: " + e.getMessage());
        }
    }

    public FileResponseMessage deleteFileFromOffer(Long fileId, Long offerId) {
        try {
            Offer offer = offerRepository.findById(offerId).orElseThrow(
                    () -> new NoSuchElementException("Offer with ID " + offerId + " not found"));
            UploadedFile fileToDelete = offer.getUploadedFiles().stream()
                    .filter(file -> file.getId().equals(fileId)).findFirst().orElseThrow(
                            () -> new NoSuchElementException("File not found with ID: " + fileId));
            offer.getUploadedFiles().remove(fileToDelete);
            uploadedFileRepository.delete(fileToDelete);
            entityManager.merge(offer);
            Path path = Paths.get(System.getProperty("user.dir"), "documents", offer.getOrderCode(),
                    fileToDelete.getFileName());
            Files.deleteIfExists(path);
            return new FileResponseMessage(
                    "File deleted successfully: " + fileToDelete.getFileName());
        } catch (NoSuchElementException e) {
            return new FileResponseMessage(e.getMessage());
        } catch (IOException e) {
            return new FileResponseMessage(
                    "Error deleting the file from storage: " + e.getMessage());
        } catch (Exception e) {
            return new FileResponseMessage("Could not delete the file. Error: " + e.getMessage());
        }
    }

    public List<UploadedFile> getFilesForOffer(Long offerId) {
        return offerRepository.findById(offerId).map(Offer::getUploadedFiles).orElseThrow(
                () -> new NoSuchElementException("Offer not found with ID " + offerId));
    }

    public UploadedFile getFileForOffer(Long offerId, Long fileId) {
        return offerRepository.findById(offerId)
                .flatMap(offer -> offer.getUploadedFiles().stream()
                        .filter(file -> file.getId().equals(fileId)).findFirst())
                .orElseThrow(() -> new NoSuchElementException("File not found with ID: " + fileId));
    }

    private String constructFileName(String originalFileName, String orderCode) {

        String extension = "";
        int extensionIndex = originalFileName.lastIndexOf('.');
        if (extensionIndex > 0) {
            extension = originalFileName.substring(extensionIndex); // Includes the dot
        }

        String safeFileName =
                originalFileName.substring(0, extensionIndex).replaceAll("[^a-zA-Z0-9\\-_]", "_");

        return safeFileName + "_" + orderCode + extension;
    }


    public String createDirectory(String orderCode) {
        // NEW: CRITICAL VALIDATION - PREVENTS DIRECTORY NAMING PROBLEMS FOR OFFERS
        String normalizedOrderCode = (orderCode == null) ? "" : orderCode.trim();
        log.info("Validating directory name integrity for Offer: original='{}', normalized='{}'", orderCode, normalizedOrderCode);

        // Create a temporary contract for validation (since we only have the orderCode)
        Contract tempContract = new Contract();
        tempContract.setOrderCode(normalizedOrderCode);

        FileNameValidationService.ValidationResult validation =
                fileNameValidationService.validateDirectoryName(normalizedOrderCode, tempContract);

        if (validation.isBlocking()) {
            String errorMsg =
                    "Invalid directory name blocked for Offer: " + validation.getSummary();
            log.error(errorMsg);
            throw new FileNameValidationException(errorMsg);
        }

        if (!validation.isValid()) {
            log.warn("Problems detected in directory name for Offer: {}", validation.getSummary());
            // Can continue with warnings, but logs the problem
        }

        log.info("Directory name validation completed successfully for Offer");

        // CORRECTION: Now create directory with validated name
        String PATH = System.getProperty("user.dir") + "/documents/";
        Path directoryPath = Paths.get(PATH, normalizedOrderCode);
        try {
            Files.createDirectories(directoryPath);
            log.info("Directory created successfully for Offer: {}", directoryPath);
        } catch (IOException e) {
            log.error("Failed to create directory for Offer: {}", directoryPath, e);
            throw new RuntimeException("Failed to create directory: " + directoryPath, e);
        }
        return directoryPath.toString();
    }


    public String generateOrderCode(Offer offer) {
        DecimalFormat df = new DecimalFormat("00000");
        String offerID = df.format(offer.getId());

        return "OFFER-" + offerID;
    }


    @Transactional
    public void associateOfferWithContract(Long offerId, Long contractId,
            HttpServletRequest request) throws Exception {
        Offer offer = findOpenOffer(offerId);
        Contract contract = contractRepository.findById(contractId)
                .orElseThrow(() -> new NoSuchElementException(
                        String.format("Contract with ID %s was NOT found", contractId)));

        entityManager.detach(offer);

        setContractDeal(offer, contract);
        contractRepository.save(contract);

        Offer offer2 = findOpenOffer(offerId);
        offer2.setStatus(OfferStatusEnum.ACCEPTED);
        save(offer2, request);
    }



}
