package uk.co.metaenterprices.api.application;

import org.junit.jupiter.api.Disabled;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import uk.co.metaenterprices.api.application.keysolver.SolverFactory;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.domain.repository.TemplateRepository;

import java.util.HashMap;
import java.util.Map;


    

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@Disabled
public class ProcessDocumentServiceTest {
    
    private Contract contract;
    private Template templateCommercialInvoice;
    private Map<String, String> templateReplacements = new HashMap<>();
    private Long packingListId;

//    @Autowired
//    ProcessDocumentService processDocumentService;
    
    @Autowired
    ContractRepository contractRepository;
    
    @Autowired
    TemplateRepository templateRepository;
    
    private final SolverFactory solverFactory;
    
    
    public ProcessDocumentServiceTest(SolverFactory solverFactory) {
        this.solverFactory = solverFactory;
    }
    

}
