package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.PackingList;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

public class CheckPackingListIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {
        boolean passed = true;
        String message = "";

        if ( (!contract.getType().equals(ContractTypeEnum.BUY)) && (contract.getPackingLists().isEmpty()) ) {
            message = "Sale must have a PackingList";
            passed = false;
        } else {
            for(PackingList pl : contract.getPackingLists()) {
               if( pl.getPacks().isEmpty()){
                   message = String.format("Packing List %s is empty", pl.getSinvNumber());
                   passed = false;
               }
            }
        }

        return new ValidationResponseDto(passed, message, true);
    }
    
}
