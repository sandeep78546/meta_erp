package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

public class CheckPurchaseOrderIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {
        boolean passed = true;
        String message = "";

        if (contract.getPurchase() == null) {
            message = "This contract doesn't have a purchase";
            passed = false;
        } else {
            if (contract.getPurchase().getMetaCompany() == null) {
                message = "The purchase MetaCompany information is required to create a Purchase Order";
                passed = false;
            }
            
            if (contract.getPurchase().getPaymentType() == null) {
                message = "The purchase Payment Type information is required to create a Purchase Order";
                passed = false;
            }
            if (contract.getPurchase().getIncoterms() == null) {
                message = "The purchase Incoterms information is required to create a Purchase Order";
                passed = false;
            }
            if (contract.getPurchase().getProducts().isEmpty()) {
                message = "A purchase must have products";
                passed = false;
            }//if
        }

        return new ValidationResponseDto(passed, message, true);
    }

}
