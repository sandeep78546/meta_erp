package uk.co.metaenterprices.api.application.validation;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.metaenterprices.api.application.ActionService;
import uk.co.metaenterprices.api.domain.enumarated.ValidationTypeEnum;

public class ValidationFactory {

    private static final Logger log = LoggerFactory.getLogger(ActionService.class);

    public static Validation create(ValidationTypeEnum type) {
        return switch (type) {
            case CHECK_PURCHASE_ORDER_INTEGRITY -> new CheckPurchaseOrderIntegrityValidation();
            case CHECK_CONTRACT_OF_SALES_INTEGRITY -> new CheckContractOfSalesIntegrityValidation();
            case CHECK_PACKING_LIST_INTEGRITY -> new CheckPackingListIntegrityValidation();
            case CHECK_DEBIT_NOTE_INTEGRITY -> new CheckDebitNoteIntegrityValidation();
            case CHECK_CREDIT_NOTE_INTEGRITY -> new CheckCreditNoteIntegrityValidation();
            case CHECK_TRANSPORT_ORDER_INTEGRITY -> new CheckTransportOrderIntegrityValidation();
            default -> new CheckPurchaseOrderIntegrityValidation();
        };

    }
    
}
