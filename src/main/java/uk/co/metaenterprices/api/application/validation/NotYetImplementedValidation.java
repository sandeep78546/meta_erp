package uk.co.metaenterprices.api.application.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.metaenterprices.api.application.ActionService;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

public class NotYetImplementedValidation implements Validation {

    private static final Logger log = LoggerFactory.getLogger(ActionService.class);

    @Override
    public ValidationResponseDto validate(Contract contract) {
        
        boolean passed = true;
        String message = "NOT YET IMPLEMENTED VALIDATION";
        log.error(message);

        return new ValidationResponseDto(passed, message, false);
    }
    
}
