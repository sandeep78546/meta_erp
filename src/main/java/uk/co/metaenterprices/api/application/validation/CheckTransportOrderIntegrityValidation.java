package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

public class CheckTransportOrderIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {
        boolean passed = true;
        String message = "";

        if(contract.getSale() == null){
            message = "Operation denied, you can't move this contract to this stage";
            passed = false;
        } else if(contract.getSale().getAddress() == null){
            message = "Missing shipping address information";
            passed = false;
        } else {
            if(contract.getSale().getShippingAddress() == null){
                message = "Please set a Shipping Address in \"Selling to\" tab";
                passed = false;
            } else {
                if (contract.getSale().getProducts().get(0).getProduct().getName() == null) {
                    if (contract.getSale().getProducts().get(0).getAssociatedContractId() == null) {
                        message = "Missing associated buyer contract for " + contract.getSale().getProducts().get(0).getProduct().getName() + " in sell";
                        passed = false;
                    }
                }
            }
        }//if
        return new ValidationResponseDto(passed, message, true);
    }

}
