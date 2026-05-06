package uk.co.metaenterprices.api.application.keysolver;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import uk.co.metaenterprices.api.domain.Template;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class SolverTest {
    
    class SolverImpl implements Solver {

        @Override
        public String evaluate(Object o) {
            return Solver.super.evaluate(o); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }

        @Override
        public Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception {
            throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
        }

        @Override
        public String unsolvedRequiredKeys(Template template, List<String> templateKeys, Map<String, String> templateReplacements) {
            return Solver.super.unsolvedRequiredKeys(template, templateKeys, templateReplacements); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }

        @Override
        public Map<String, String> populateTemplateReplacements(List<String> templateKeys, Map<String, String> templateReplacements, Map<String, String> allReplacements) {
            return Solver.super.populateTemplateReplacements(templateKeys, templateReplacements, allReplacements); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }

        @Override
        public String finalReplacements(String html, Map<String, String> templateReplacements) {
            return Solver.super.finalReplacements(html, templateReplacements); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/OverriddenMethodBody
        }
        
    }
    
    
    @Test
    @DisplayName(value = "Should evaluate String as VALID")
    public void shouldEvaluateStringAsValid() {

        String s = "ABC";    
        
        SolverImpl impl = new SolverImpl();
        
        assertTrue(impl.evaluate(s).equals("ABC"));
        
    }

    
    @Test
    @DisplayName(value = "Should evaluate String as INVALID")
    public void shouldEvaluateStringAsInvalid() {

        String s = null;    
        
        SolverImpl impl = new SolverImpl();
        
        assertTrue(impl.evaluate(s).equals(""));
        
    }

    
    @Test
    @DisplayName(value = "Should evaluate Double as VALID")
    public void shouldEvaluateDoubleAsValid() {

        double d = 3.14;    
        
        SolverImpl impl = new SolverImpl();
        
        assertTrue(impl.evaluate(d).equals("3.14"));
        
    }
    
    
    
}
