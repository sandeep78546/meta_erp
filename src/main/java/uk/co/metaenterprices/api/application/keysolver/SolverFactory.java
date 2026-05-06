package uk.co.metaenterprices.api.application.keysolver;

import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;

public interface SolverFactory {
    
    Solver create(TemplateTypeEnum type);
    
}
