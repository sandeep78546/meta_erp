package uk.co.metaenterprices.api.application;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.application.keysolver.CreditNoteDetachedSolver;
import uk.co.metaenterprices.api.application.keysolver.DebitNoteDetachedSolver;
import uk.co.metaenterprices.api.application.keysolver.Solver;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;
import uk.co.metaenterprices.api.domain.repository.*;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class DetachedNoteService {

    private final GeneratedFileRepository generatedFileRepository;
    private final DealProductRepository dealProductRepository;
    private final CreditDebitTypeRepository creditDebitTypeRepository;
    private final ProcessDocumentService processDocumentService;
    private final ContractRepository contractRepository;
    private final CreditNoteDetachedSolver creditNoteDetachedSolver;
    private final DebitNoteDetachedSolver debitNoteDetachedSolver;
    private final TemplateRepository templateRepository;
    private final DetachedNoteRepository detachedNoteRepository;
    private final GeneratedFileService generatedFileService;

    static final Logger log = LoggerFactory.getLogger(DetachedNoteService.class);

    public DetachedNoteService(CreditDebitTypeRepository creditDebitTypeRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService, ProcessDocumentService processDocumentService, ContractRepository contractRepository, CreditNoteDetachedSolver creditNoteDetachedSolver, DebitNoteDetachedSolver debitNoteDetachedSolver, TemplateRepository templateRepository, DetachedNoteRepository detachedNoteRepository, GeneratedFileService generatedFileService, GeneratedFileRepository generatedFileRepository, DealProductRepository dealProductRepository) {
        this.creditDebitTypeRepository = creditDebitTypeRepository;
        this.processDocumentService = processDocumentService;
        this.contractRepository = contractRepository;
        this.creditNoteDetachedSolver = creditNoteDetachedSolver;
        this.debitNoteDetachedSolver = debitNoteDetachedSolver;
        this.templateRepository = templateRepository;
        this.detachedNoteRepository = detachedNoteRepository;
        this.generatedFileService = generatedFileService;
        this.generatedFileRepository = generatedFileRepository;
        this.dealProductRepository = dealProductRepository;
    }


    public List<DetachedNote> listByContract(Long contractId) {
        return detachedNoteRepository.findAllByContractId(contractId);
    }


    public void save(DetachedNote note, HttpServletRequest request)  throws Exception {
        try {
            validateNote(note);
        } catch (Exception e) {
            throw new IllegalArgumentException("Detached note is invalid -> " + e.getMessage());
        }//try

        detachedNoteRepository.save(note);

        generateDocument(note.getId(),request);
    }


    private void validateNote(DetachedNote note) throws Exception {
        contractRepository.findById(note.getContractId())
                .orElseThrow(() -> new IllegalArgumentException("There is no contract with ID " + note.getContractId()));

        if (!note.getKind().getLabel().equals("DEBIT") && !note.getKind().getLabel().equals("CREDIT")) {
            throw new IllegalArgumentException("The note kind is invalid: " + note.getKind().getLabel());
        }

        if (note.getGeneratedFileId() != null) {
            generatedFileRepository.findById(note.getGeneratedFileId())
                    .orElseThrow(() -> new IllegalArgumentException("There is no generated file with ID " + note.getGeneratedFileId()));
        }

        for (DetachedNoteDetail detail: note.getDetails()) {
            creditDebitTypeRepository.findById(detail.getCreditDebitTypeId())
                    .orElseThrow(() -> new IllegalArgumentException("No credit / debit type was found with ID " + detail.getCreditDebitTypeId()));

            dealProductRepository.findById(detail.getDealProductId())
                    .orElseThrow(() -> new IllegalArgumentException("No DealProduct was found with ID " + detail.getDealProductId()));
        }

    }


    @Transactional
    public void removeDocument(Long id) throws Exception {
        DetachedNote note = detachedNoteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No detached note was found with ID " + id));

        generatedFileService.delete(note.getGeneratedFileId());

        note.setGeneratedFileId(null);

        detachedNoteRepository.save(note);
    }


    public void generateDocument(Long detachedNoteId, HttpServletRequest request) throws Exception {
        Solver solver;
        Template template;

        DetachedNote note = detachedNoteRepository.findById(detachedNoteId)
                .orElseThrow(() -> new NoSuchElementException("No detached note was found with ID " + detachedNoteId));

        String noteKind = note.getKind().getLabel();

        Contract contract = contractRepository.findById(note.getContractId())
                .orElseThrow(() -> new NoSuchElementException("No contract with ID " + note.getContractId() + " was found"));

        solver = getSolver(noteKind, note);

        template = getTemplate(noteKind, contract);

        GeneratedFile generatedFile = processDocumentService.singleDocumentGeneration(null,template, template.getKeys(), note.getGeneratedFileId(), solver, contract, request);

        assignGeneratedFileIdToNote(generatedFile, note);

    }

    private void assignGeneratedFileIdToNote(GeneratedFile generatedFile, DetachedNote note) throws Exception {
        if (generatedFile == null) {
            throw new IllegalArgumentException("Generated file is NULL");
        }

        log.info("Setting GeneratedFileId to note");
        note.setGeneratedFileId(generatedFile.getId());

        detachedNoteRepository.save(note);
        log.info("GeneratedFileId {} was set to note with ID {}", generatedFile.getId(), note.getId());
    }

    private Template getTemplate(String noteKind, Contract contract) throws Exception {
        Long languageID =  null;
        TemplateTypeEnum type = null;
        if (noteKind.equals("CREDIT")) {
            type = TemplateTypeEnum.CREDIT_NOTE_DETACHED;
            languageID = creditNoteDetachedSolver.findLanguageId(contract, type);
        } else {
            if (noteKind.equals("DEBIT")) {
                type = TemplateTypeEnum.DEBIT_NOTE_DETACHED;
                languageID = debitNoteDetachedSolver.findLanguageId(contract, type);
            }
        }

        return templateRepository.findByTypeAndLanguageId(type, languageID);
    }

    private Solver getSolver(String noteKind, DetachedNote note) {
        Solver solver;
        if (noteKind.equals("CREDIT")) {
            solver = creditNoteDetachedSolver;
            ((CreditNoteDetachedSolver) solver).setNote(note);
        } else {
            solver = debitNoteDetachedSolver;
            ((DebitNoteDetachedSolver) solver).setNote(note);
        }
        return solver;
    }


    public void delete(Long id) throws Exception {
        DetachedNote note = detachedNoteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No detached note was found with ID " + id));

        if (note.getGeneratedFileId() != null) {
            generatedFileService.delete(note.getGeneratedFileId());
        }

        detachedNoteRepository.deleteById(id);
    }

    public DetachedNote getById(Long id) {

        return detachedNoteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("No detached note was found with ID " + id));
    }


}
