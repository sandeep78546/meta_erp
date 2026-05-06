package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

public class CheckDebitNoteIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {
        
        String message = "";
        boolean abortProcess = true;

        boolean passed = contract.isDebitNote();

        if (!passed) {
            message = "No debit was found to generate a debit note";
            abortProcess = false;
        }//if

        return new ValidationResponseDto(passed, message, abortProcess);
    }
    
}
