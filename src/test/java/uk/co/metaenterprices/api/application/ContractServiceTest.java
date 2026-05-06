package uk.co.metaenterprices.api.application;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.SpringBootTest;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Deal;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@SpringBootTest
public class ContractServiceTest {
    @Mock
    private ContractRepository contractRepository;

    @InjectMocks
    private ContractService contractService;


    private Contract purchaseOnlyContract;

    void configureContracts() {
        purchaseOnlyContract = new Contract();
        purchaseOnlyContract.setId(1L);
        purchaseOnlyContract.setDescription("Purchase only contract");
        purchaseOnlyContract.setStatus(ContractStatusEnum.OPEN);
        purchaseOnlyContract.setType(ContractTypeEnum.BUY);

        Deal purchaseOnlyDeal = new Deal();
        purchaseOnlyDeal.setId(2L);

        purchaseOnlyContract.setPurchase(purchaseOnlyDeal);
        //Add more info as you need
    }

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
}


    private static final Logger log = LoggerFactory.getLogger(ActionService.class);



    @Test
    public void shouldListAllAssociationStatus() {
        List<AssociationStatusEnum> status = contractRepository.findAll().stream().map(c -> c.getAssociationStatus()).collect(Collectors.toList());

        status.forEach(s -> log.info(s.toString()));

        assertFalse(status.isEmpty());


    }

    @Test
    @DisplayName("Update Status to CANCELLED")
    void updateStatusToCancelled() throws Exception {
        Long contractId = 1L;
        Contract mockContract = new Contract();
        mockContract.setId(contractId);
        mockContract.setStatus(ContractStatusEnum.OPEN);

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);

        when(contractRepository.findById(eq(contractId))).thenReturn(Optional.of(mockContract));
        when(contractRepository.save(any(Contract.class))).thenAnswer(invocation -> invocation.getArgument(0));

        contractService.updateStatus(contractId, ContractStatusEnum.CANCELLED, mockRequest);

        verify(contractRepository).save(mockContract);
        verify(contractRepository, times(1)).getReferenceById(contractId);
        assert mockContract.getStatus() == ContractStatusEnum.CANCELLED;
    }

    @Test
    @DisplayName("Update Status to CLOSED")
    void updateStatusToClosed() throws Exception {
        Long contractId = 2L;
        Contract mockContract = new Contract();
        mockContract.setId(contractId);
        mockContract.setStatus(ContractStatusEnum.OPEN);

        HttpServletRequest mockRequest = mock(HttpServletRequest.class);

        when(contractRepository.findById(eq(contractId))).thenReturn(Optional.of(mockContract));
        when(contractRepository.save(any(Contract.class))).thenAnswer(invocation -> invocation.getArgument(0));

        contractService.updateStatus(contractId, ContractStatusEnum.CLOSED, mockRequest);

        verify(contractRepository).save(mockContract);
        verify(contractRepository, times(1)).getReferenceById(contractId);
        assert mockContract.getStatus() == ContractStatusEnum.CLOSED;
    }


    // Additional tests can be written for scenarios like:
    // - Contract not found
    // - Contract already in the desired state
    // - Contract with pending payments or associations preventing closure
    // - etc.

/*
    @Test
    public void shouldReturnOpenedContracts() throws Exception {
        String status = "OPENED";
        try {
            assertTrue(contractService.listByStatus(status).stream().allMatch(c -> c.status().equals(status)));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }*/


}
