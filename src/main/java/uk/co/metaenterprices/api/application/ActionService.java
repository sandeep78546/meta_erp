package uk.co.metaenterprices.api.application;

import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.validation.ValidationFactory;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Stage;
import uk.co.metaenterprices.api.domain.StageAction;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;
import uk.co.metaenterprices.api.domain.enumarated.ActionTriggerEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.StageRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;
import uk.co.metaenterprices.api.infra.exception.ValidationException;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.Comparator;
import java.util.NoSuchElementException;

@Service
public class ActionService {

    private final EntityManager entityManager;

    private final ContractRepository contractRepository;
    
    private final StageRepository stageRepository;
    
    private final LogService logService;
    
    private final ProcessDocumentService processDocumentService;
    
    private final UserService userService;

    private final TemplateRepository templateRepository;

    private final ContractService contractService;
    
    private static final Logger log = LoggerFactory.getLogger(ActionService.class);
    
    public ActionService(
            EntityManager entityManager,
            ContractRepository contractRepository,
            StageRepository stageRepository,
            LogService logService,
            UserService userService,
            ProcessDocumentService processDocumentService, ContractService contractService, TemplateRepository templateRepository, ContractService contractService1
    ) {
        this.entityManager = entityManager;
        this.contractRepository = contractRepository;
        this.stageRepository = stageRepository;
        this.userService = userService;
        this.logService = logService;
        this.processDocumentService = processDocumentService;
        this.templateRepository = templateRepository;
        this.contractService = contractService1;
    }

    public void perform(Contract contract, Stage oldStage, Stage newStage, HttpServletRequest request) throws Exception {

        log.info(" = = = Starting transition from {} to {} = = =  ", oldStage.getDescription(), newStage.getDescription());
        log.info("Contract  {} ", contract.getOrderCode());
        
        log.info("Executing OUT actions");
        
        for (StageAction stageAction : oldStage.getStageActions().stream()
                .sorted(Comparator.comparingInt(StageAction::getPriority))
                .toList()) {

            if (stageAction.getContractTypesNotAllowed().contains(contract.getType())) {
                log.info("Action {} not allowed for ContractType {}", stageAction.getAction().getName(), contract.getType());
                throw new ValidationException("This contract type is not allowed in this stage");
            }//

            log.info("Action  {} ", stageAction.getAction().getName());

            if (stageAction.getTriggerType().equals(ActionTriggerEnum.OUT)) {

                log.info("Executing OUT action {} ", stageAction.getAction().getName());

                if (validate(contract, stageAction)) {
                    processStageAction(stageAction, contract, request);
                }//if

            }//if
            
        }//for

        log.info("Finishing OUT actions");

        log.info("Executing IN actions");

        for (StageAction stageAction : newStage.getStageActions().stream()
                .sorted(Comparator.comparingInt(StageAction::getPriority))
                .toList()) {

            if (stageAction.getContractTypesNotAllowed().contains(contract.getType())) {
                log.info("Action {} not allowed for ContractType {}", stageAction.getAction().getName(), contract.getType());
                throw new ValidationException("This contract type is not allowed in this stage");
            }//

            log.info("Action  {} ", stageAction.getAction().getName());

            if (stageAction.getTriggerType().equals(ActionTriggerEnum.IN)) {

                log.info("Executing IN action {} ", stageAction.getAction().getName());

                if (validate(contract, stageAction)) {
                    processStageAction(stageAction, contract, request);
                }//if

            }//if
        }//for

        log.info("Finishing IN actions");
            
        log.info(" = = = Transition from {} to {} finished = = = ", oldStage.getDescription(), newStage.getDescription());
    }


    public void perform(Contract contract, HttpServletRequest request) throws Exception {
        
        Stage currentStage = stageRepository.getReferenceById(contract.getStageContractId());

        for (StageAction stageAction : currentStage.getStageActions()) {

            if (stageAction.getContractTypesNotAllowed().contains(contract.getType())) {
                log.info("Action {} not allowed for ContractType {}", stageAction.getAction().getName(), contract.getType());
                break;

            }//
            log.info("Action  {} ", stageAction.getAction().getName());
            
            if (stageAction.getTriggerType().equals(ActionTriggerEnum.MIDDLE)) {

                log.info("Executing MIDDLE action {} ", stageAction.getAction().getName());

                if (validate(contract, stageAction)) {
                    processStageAction(stageAction, contract, request);
                }//if
            }
        }
        
    }


    public boolean validateTransition(Long oldStage, Long newStage) {
        return oldStage >= newStage && newStage - oldStage <= 1;
    }

    private boolean validate(Contract contract, StageAction stageAction) throws Exception {

        if (stageAction.getAction().getValidationType() !=  null) {
        
            log.info("Executing validation type {} ", stageAction.getAction().getValidationType());

            ValidationResponseDto validationResponse =  ValidationFactory.create(stageAction.getAction().getValidationType()).validate(contract);

            if (!validationResponse.passed()) {
                if (validationResponse.abortProcess()) {
                    if (validationResponse.message().isEmpty()) {
                        log.error("Unknown validation error for type {} ", stageAction.getAction().getValidationType());
                        throw new ValidationException("Validation error");
                    } else {
                        log.error("Error {} while validating type {} ", validationResponse.message(), stageAction.getAction().getValidationType());
                        throw new ValidationException(validationResponse.message());
                    }//if
                } else {
                    log.error("Error {} while validating type {} ", validationResponse.message(), stageAction.getAction().getValidationType());
                }//if
            } else {
                log.info("PASSED {} validation", stageAction.getAction().getValidationType());
            }//if

            return validationResponse.passed();

        }

        return true;
    }

    @Transactional
    public void move(Long contractId, Long stageId, HttpServletRequest request) throws Exception {

        var contract = contractRepository.findById(contractId).orElseThrow(() -> new NoSuchElementException("Contract not found with ID: " + contractId));
        var oldStage = stageRepository.getReferenceById(contract.getStageContractId());
        var newStage = stageRepository.getReferenceById(stageId);

        perform(contract, oldStage, newStage, request);

        oldStage.getContracts().remove(contract);
        newStage.getContracts().add(contract);
        contract.setStageContractId(newStage.getId());

        entityManager.merge(oldStage);
        entityManager.merge(newStage);
        entityManager.merge(contract);

        var user = userService.findUserByToken(request);
        logService.register(ModuleEnum.CONTRACT, contract.getId(), user.getId(), LogActionEnum.CHANGE_STAGE, "FROM: "
                + oldStage.getDescription()
                + " => "
                + newStage.getDescription());
    }

    private void processStageAction(StageAction stageAction, Contract contract, HttpServletRequest request) throws Exception {
        
        if (!stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.COMMERCIAL_INVOICE) &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.PURCHASE_ORDER)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.EXPORT_LIABILITY)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.SPECIMEN_CONTRACT)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.PROFORMA_INVOICE)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.TRANSPORT_ORDER)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.PACKING_LIST)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.PSIC)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.CREDIT_NOTE)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.DEBIT_NOTE)  &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.CONTRACT_OF_SALES) &&
            !stageAction.getAction().getTemplateType().equals(TemplateTypeEnum.DELIVERY_NOTE)) {
            log.warn("Template type {} NOT YET SUPPORTED", stageAction.getAction().getTemplateType());
            return;
        }//if
        
        log.info("Searching for template type {} ", stageAction.getAction().getTemplateType());
        Template template = templateRepository.findByTypeAndLanguageId(stageAction.getAction().getTemplate().getType(), contractService.getLanguageIdFromContract(contract));
        
        //TODO: Tirar esse IF quando todas as ações tiverem um Template
        /*if (template == null) {
            template = templateRepository.findByType(stageAction.getAction().getTemplateType());
        }//if*/

        if (template != null) {
            processDocumentService.process(null, template, contract, request);
        } else {
            log.warn("Template type {} NOT FOUND", stageAction.getAction().getTemplateType());
        }//if
    }
    
}