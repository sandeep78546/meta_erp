package uk.co.metaenterprices.api.application;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class PurchaseTest {

    private static final Logger log = LoggerFactory.getLogger(ActionService.class);

    @Autowired
    ContractRepository contractRepository;

    @Test
    public void shouldReturnCOmplexDataTypes() {
        Contract contract = contractRepository.getReferenceById(1L);
        log.info("Currency " + contract.getPurchase().getCurrency().toString());
        log.info("Dollar " + contract.getPurchase().getDollarConvertionRate().toString());
        log.info("MetaCOmpany " + contract.getPurchase().getMetaCompany().toString());
        log.info("ContactRepresentative " + contract.getPurchase().getContactRepresentative().toString());
//        log.info("Origin Address " + contract.getPurchase().getOriginAddress().toString());
        log.info("PaymentAccounts " + contract.getPurchase().getPaymentAccount().toString());
        log.info("PaymentTermsType " + contract.getPurchase().getPaymentTermsType().toString());
        log.info("PaymentType " + contract.getPurchase().getPaymentType().toString());
        log.info("Products " + contract.getPurchase().getProducts().toString());
        
        assertTrue(true);
        
    } 
    
    
}
