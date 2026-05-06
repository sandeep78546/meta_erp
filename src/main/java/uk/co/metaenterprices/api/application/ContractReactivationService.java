package uk.co.metaenterprices.api.application;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;

import java.util.NoSuchElementException;

@Service
public class ContractReactivationService {

    private static final Logger log = LoggerFactory.getLogger(ContractReactivationService.class);

    private final ContractRepository contractRepository;

    public ContractReactivationService(ContractRepository contractRepository) {
        this.contractRepository = contractRepository;
    }

    public void reactivate(Long contractId) throws RuntimeException {
        log.info("About to reactivate contract ID {}", contractId);

        Contract contract = contractRepository.findById(contractId).orElseThrow(
                () -> new NoSuchElementException("No contract found with ID " + contractId));

        if (canBeReactivated(contract)) {
            contract.setStatus(ContractStatusEnum.OPEN);
            contract.setCloseDate(null);
            contractRepository.save(contract);
        }//if

        log.info("Contract {} with ID {} has been reactivated", contract.getOrderCode(), contractId);
    }

    private boolean canBeReactivated(Contract contract) {
        if (contract.getStatus().equals(ContractStatusEnum.CANCELLED)) {
            String message = String.format("Current contract %s status (%s) cannot be reactivated ",  contract.getOrderCode(), contract.getStatus());
            log.error(message);
            throw new IllegalArgumentException(message);
        }//if

        if (contract.getStatus().equals(ContractStatusEnum.OPEN)) {
            String message = "Contract is already open: " + contract.getOrderCode();
            log.error(message);
            throw new IllegalArgumentException(message);
        }//if

        return true;
    }

}
