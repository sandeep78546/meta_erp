package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

public class CheckContractOfSalesIntegrityValidation implements Validation {

    @Override
    public ValidationResponseDto validate(Contract contract) {

        boolean passed = true;
        String message = "";
        // Check if the contract is for selling and has no products
        if (contract.getType().equals(ContractTypeEnum.SELL) || contract.getType().equals(ContractTypeEnum.BUY_AND_SELL)) {

            // Check if the sale information is missing
            if (contract.getSale() == null) {
                message = "Sale information is required to generate the Contract of Sales";
                passed = false;
            } else {
                // Check if the sale Meta Company is missing
                if (contract.getSale().getMetaCompany() == null) {
                    message = "A sale Meta Company is required to generate the Contract of Sales";
                    passed = false;
                }
                // Check if the sale has no products
                if (contract.getSale().getProducts().isEmpty()) {
                    message = "Seller contract should have products";
                    passed = false;
                } else {
                    // Check if the sale payment type information is missing
                    if (contract.getSale().getPaymentType() == null) {
                        message = "The sale payment type information is required to move forward";
                        passed = false;
                    }
                }
            }
        } else if (contract.getType().equals(ContractTypeEnum.BUY)) {
            message = "This contract is not a Sales Contract";
            passed = false;
        }

        if (contract.getType().equals(ContractTypeEnum.BUY_AND_SELL) && (contract.getPurchase() == null || contract.getPurchase().getPaymentType() == null)) {
            message = "The purchase payment type information is required to move forward";
            passed = false;
        }

        return new ValidationResponseDto(passed, message, true);
    }

}
