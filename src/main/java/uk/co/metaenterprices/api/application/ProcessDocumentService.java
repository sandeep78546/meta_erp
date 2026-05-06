package uk.co.metaenterprices.api.application;

import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.keysolver.GeneralSolver;
import uk.co.metaenterprices.api.application.keysolver.Solver;
import uk.co.metaenterprices.api.application.keysolver.SolverFactory;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.GeneratedFileRepository;
import uk.co.metaenterprices.api.domain.repository.PackingListRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;
import uk.co.metaenterprices.api.infra.exception.RequiredKeyNotProvidedException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogRepository;
import uk.co.metaenterprices.api.infra.log.LogService;
import uk.co.metaenterprices.api.infra.messages.Messages;

import java.util.*;

@Service
public class ProcessDocumentService {

    private final LogService logService;
    private Map<String, String> allReplacements = new HashMap<>();
    private Map<String, String> templateReplacements = new HashMap<>();
    private List<String> templateKeys = new ArrayList<String>();

    private final GeneratedFileService generatedFileService;
    private final SolverFactory solverFactory;
    private final GeneratedFileRepository generatedFileRepository;
    private final TemplateRepository templateRepository;
    private final ContractRepository contractRepository;
    private final ContractService contractService;
    private final UserService userService;
    private final LogRepository logRepository;
    private final PackingListRepository  packingListRepository;



    private static final Logger log = LoggerFactory.getLogger(ProcessDocumentService.class);

    public ProcessDocumentService(GeneratedFileService generatedFileService,
                                  SolverFactory solverFactory,
                                  GeneratedFileRepository generatedFileRepository,
                                  TemplateRepository templateRepository,
                                  ContractRepository contractRepository,
                                  ContractService contractService,
                                  LogService logService,
                                  UserService userService,
                                  LogRepository logRepository, PackingListRepository packingListRepository) {

        this.generatedFileService = generatedFileService;
        this.solverFactory = solverFactory;
        this.generatedFileRepository = generatedFileRepository;
        this.templateRepository = templateRepository;
        this.contractRepository = contractRepository;
        this.contractService = contractService;
        this.logService = logService;
        this.userService = userService;
        this.logRepository = logRepository;
        this.packingListRepository = packingListRepository;
    }


    public void process(Long generatedFileId, Template template, Contract contract, HttpServletRequest request) throws Exception {

        log.info("Getting keys from this template");
        templateKeys = template.getKeys();

        log.info("Creating solver of type {}", template.getType());
        Solver solver = solverFactory.create(template.getType());

        if (solver instanceof GeneralSolver) {
            String message = String.format("Solver of type %s NOT FOUND", template.getType());
            log.error(message);
            throw new NoSuchElementException(message);
        }//if

        switch (template.getType()) {
            case PACKING_LIST, COMMERCIAL_INVOICE ->
                    multiDocumentGeneration(generatedFileId, template, templateKeys, solver, contract, request);
            case DEBIT_NOTE, CREDIT_NOTE ->
                    processCreditAndDebitNote(generatedFileId, template, templateKeys, solver, contract, request);
            default -> singleDocumentGeneration(null,template, templateKeys, generatedFileId, solver, contract, request);
        }
    }

    private void processCreditAndDebitNote(Long generatedFileId, Template template, List<String> templateKeys, Solver solver, Contract contract, HttpServletRequest request) throws Exception {
        if (generateCreditNote(template, templateKeys, solver, contract, request)) {
            singleDocumentGeneration(null,template, templateKeys, generatedFileId, solver, contract, request);
        }

        if (generateDebitNote(template, templateKeys, solver, contract, request)) {
            singleDocumentGeneration(null,template, templateKeys, generatedFileId, solver, contract, request);
        }
    }

    private boolean generateCreditNote(Template template, List<String> templateKeys, Solver solver, Contract contract, HttpServletRequest request) {
        if (template.getType().equals(TemplateTypeEnum.CREDIT_NOTE)) {
            return contract.isCreditNote();
        }
        return false;
    }

    private boolean generateDebitNote(Template template, List<String> templateKeys, Solver solver, Contract contract, HttpServletRequest request) {
        if (template.getType().equals(TemplateTypeEnum.DEBIT_NOTE)) {
            return contract.isDebitNote();
        }
        return false;
    }

    public void process(Template template, Offer offer, HttpServletRequest request) throws Exception {

        log.info("Getting keys from this template");
        templateKeys = template.getKeys();

        log.info("Creating solver of type {}", template.getType());
        Solver solver = solverFactory.create(template.getType());

        if (solver instanceof GeneralSolver) {
            String message = String.format("Solver of type %s NOT FOUND", template.getType());
            log.error(message);
            throw new NoSuchElementException(message);
        }//if

        singleDocumentGeneration(null, template, templateKeys, null, solver, offer, request);
    }


    private void multiDocumentGeneration(Long generatedFileId, Template template, List<String> templateKeys, Solver solver, Contract contract, HttpServletRequest request) throws Exception {
        log.info("Multi document generation");

        for (PackingList p : contract.getPackingLists()) {
            singleDocumentGeneration(p.getId(), template, templateKeys, generatedFileId, solver, contract, request);
        }//for
    }


    public GeneratedFile singleDocumentGeneration(Long packingListId, Template template, List<String> templateKeys, Long generatedFileId, Solver solver, Object entity, HttpServletRequest request) throws Exception {
        log.info("Single document generation");

        log.info("Decoding template content");
        String html = template.getDecodedContent();

        templateReplacements = solver.solve(templateKeys, null, packingListId, entity, request);

        String unsolvedKeys = solver.unsolvedRequiredKeys(template, templateKeys, templateReplacements);

        if (!unsolvedKeys.isEmpty()) {
            log.error("UNSOLVED REQUIRED KEY(S): " + unsolvedKeys);
            String message = String.format("Information required to create %s was not found: %s",
                    template.getName(),
                    Messages.formatUnsolvedKeys(unsolvedKeys));

            throw new RequiredKeyNotProvidedException(message);
        }//if

        log.info("Applying final replacements");
        html = solver.finalReplacements(html, templateReplacements);

        GeneratedFile generatedFile = new GeneratedFile();

        if (entity instanceof Contract) {
            Contract contract = (Contract) entity;
            log.info("About to persist generated file of type {}. The file contains {} bytes and belongs to Contract {}", template.getType(), html.length(), contract.getOrderCode());
            generatedFile = generatedFileService.persistGeneratedFile(packingListId, contract, template, generatedFileId, html);
        } else if (entity instanceof Offer) {
            Offer offer = (Offer) entity;
            log.info("About to persist generated file of type {}. The file contains {} bytes for Offer", template.getType(), html.length());
            generatedFile = generatedFileService.persistGeneratedFile(offer, template, generatedFileId, html);
        }

        return generatedFile;
    }


    public void regenerate(Long generatedFileId, Long contractId, HttpServletRequest request) throws Exception {
        log.info("Document REGENERATION requested for GeneratedFile ID {} and Contract ID {}", generatedFileId, contractId);

        GeneratedFile generatedFile = generatedFileRepository.findById(generatedFileId).orElseThrow(() -> new NoSuchElementException(String.format("No GeneratedFile with ID %s was found", generatedFileId)));

        registerHistoryLog(generatedFile, request);

        log.info("GeneratedFile to be regenerated: {}", generatedFile.getName());

        Contract contract = contractRepository.findById(contractId).orElseThrow(() -> new NoSuchElementException(String.format("No contract with ID %s was found", contractId)));
        log.info("Contract: {}", contract.getOrderCode());

        Long templateId = generatedFile.getTemplateId();

        Template baseTemplate = templateRepository.findById(templateId).orElseThrow(() -> new NoSuchElementException(String.format("No template with ID %s was found", templateId)));

        Template template = templateRepository.findByTypeAndLanguageId(baseTemplate.getType(), getLanguageIdFromTemplate(baseTemplate, contract));

        log.info("Found template type {} with ID {} and LanguageId {}", template.getType(), template.getId(), template.getLanguageId());

        process(generatedFileId, template, contract, request);

        log.info("Document REGENERATION finished");
    }

    private void registerHistoryLog(GeneratedFile generatedFile, HttpServletRequest request) {
        User user = userService.findUserByToken(request);

        JSONObject jsonHistory = new JSONObject();

        Long version = logRepository.countLogsByModuleAndDataId(ModuleEnum.GENERATED_FILE, generatedFile.getId());
        version = version + 1;
        jsonHistory.put("id", generatedFile.getId());
        jsonHistory.put("version", version);
        jsonHistory.put("name", generatedFile.getName());
        jsonHistory.put("content", generatedFile.getContent());
        jsonHistory.put("contractId", generatedFile.getContract().getId());

        logService.register(ModuleEnum.GENERATED_FILE, generatedFile.getId(), user.getId(), LogActionEnum.UPDATED, jsonHistory.toString());
    }

    private Long getLanguageIdFromTemplate(Template template, Contract contract){

        if (template.getType().equals( TemplateTypeEnum.PURCHASE_ORDER)) {
            return contract.getPurchase().getContact().getLanguage().getId();
        } else {
            return contract.getSale().getContact().getLanguage().getId();
        }
    }

    public void generatePackingListRelatedDocuments(Long contractId, Long packingListId, HttpServletRequest request) throws Exception {
        log.info("Documents will be generate for packingList ID {} of contract ID {}", packingListId, contractId);

        Contract contract = contractRepository.findById(contractId).orElseThrow(() ->
                new NoSuchElementException(String.format("No contract with ID %s was found", contractId)));

        log.info("Contract: {}", contract.getOrderCode());

        PackingList packingList = packingListRepository.findById(packingListId).orElseThrow(() ->
                new NoSuchElementException(String.format("No PackingList with ID %s was found", packingListId)));

        generatePackingListRelatedDocument(contract, packingListId, TemplateTypeEnum.COMMERCIAL_INVOICE, request);

        generatePackingListRelatedDocument(contract, packingListId, TemplateTypeEnum.PACKING_LIST, request);

        log.info("Documents related to PackingList ID {} of contract ID {} were generated.", packingListId, contractId);
    }


    private void generatePackingListRelatedDocument(Contract contract, Long packingListId, TemplateTypeEnum templateType, HttpServletRequest request) throws Exception {
        log.info("About to generate document of type {} for contract {} and packingList with ID {}", templateType, contract.getOrderCode(),  packingListId);

        Template template = findTemplate(contract, templateType).orElseThrow(() ->
                new NoSuchElementException(String.format("No %s template was found for contract %s", templateType, contract.getOrderCode())));

        templateKeys = template.getKeys();
        Solver solver = solverFactory.create(template.getType());
        singleDocumentGeneration(packingListId, template, templateKeys, null, solver, contract, request);

        log.info("Document of type {} generated for contract {} and packingList with ID {}", templateType, contract.getOrderCode(), packingListId);
    }


    private Optional<Template> findTemplate(Contract contract, TemplateTypeEnum templateType) {
        log.info("Looking for a {} template for contract {}", templateType, contract.getOrderCode());
        Long languageId = null;
        try {
            Solver solver = new GeneralSolver();
            languageId = solver.findLanguageId(contract, templateType);
        } catch (Exception e) {
            log.error("Error searching for the language. Contract {} template type {}: {}", contract.getOrderCode(), templateType, e.getMessage());
            return Optional.empty();
        }//try
        log.info("Language with ID {} was found for contract {} amd template type {}", languageId, contract.getOrderCode(), templateType);

        Template template = templateRepository.findByTypeAndLanguageId(templateType,languageId);

        if (template == null) {
            log.error("A template WAS NOT found for contract {} amd template type {}", contract.getOrderCode(), templateType);
        } else {
            log.info("Template with ID {} was found for contract {} amd template type {}", template.getId(), contract.getOrderCode(), templateType);
        }//if

        return Optional.ofNullable(template);
    }
}        
