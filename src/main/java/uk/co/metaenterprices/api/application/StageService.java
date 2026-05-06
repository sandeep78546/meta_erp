package uk.co.metaenterprices.api.application;

import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Stage;
import uk.co.metaenterprices.api.domain.repository.StageRepository;

import java.util.NoSuchElementException;

@Service
public class StageService {

    private final ContractService contractService;
    private final StageRepository stageRepository;


    public StageService(ContractService contractService, StageRepository stageRepository) {
        this.contractService = contractService;
        this.stageRepository = stageRepository;
    }

    public boolean isInFirstStage(Contract contract) throws Exception {
        Stage stage = stageRepository.findByActiveTrueAndPositionEquals(0l).stream().findFirst()
                .orElseThrow(() -> new NoSuchElementException("Stage with position equals 0 not found"));

        return stage.getContracts().contains(contract);
    }
}
