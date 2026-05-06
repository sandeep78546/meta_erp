package uk.co.metaenterprices.api.application.keysolver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeneralSolver implements Solver {
    
    private Map<String, String> replacements = new HashMap<>();
    
    private Contract contract;
    
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    private static final Logger log = LoggerFactory.getLogger(GeneralSolver.class);


    
    @Override
    public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
        
        castObjects(objects);

        replacements.put("{contract_date}", (contract.getDueDate() != null) ? contract.getDueDate().format(formatter) : "");
        
        return populateTemplateReplacements(templateKeys, templateReplacements, replacements);
    }

    
    private void castObjects(Object... objects) {
        log.info("Casting objects");
        for (Object o: objects) {
            if (o instanceof Contract) {
                this.contract = (Contract) o;
                log.info("Object of type Contract found. Class cast was done.");
            }//if
        }//for
        log.info("Finishing casting objects");
    }
    
    
}
