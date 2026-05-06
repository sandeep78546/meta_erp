package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

public class CheckCreditNoteIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {
        
        String message = "";
        boolean abortProcess = true;

        boolean passed = contract.isCreditNote();

        if (!passed) {
            message = "No credit was found to generate a credit note";
            abortProcess = false;
        }//if

        return new ValidationResponseDto(passed, message, abortProcess);
    }
    
}
