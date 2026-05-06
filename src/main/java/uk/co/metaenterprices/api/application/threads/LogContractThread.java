package uk.co.metaenterprices.api.application.threads;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import uk.co.metaenterprices.api.application.JsonComparatorService;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ContractLogDto;
import uk.co.metaenterprices.api.domain.dto.ContractUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ContractRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

@Component
public class LogContractThread implements Runnable {

    // private ContractUpdateDto oldContract;
    private Long userId;
    private Long contractId;
    LogService logService;
    JsonComparatorService jsonComparatorService;
    private String newContract;
    private String oldContract;
    private ContractRepository contractRepository;

    LogActionEnum logActionEnum;

    public LogContractThread(LogService logService, JsonComparatorService jsonComparatorService, ContractRepository contractRepository) {
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.contractRepository = contractRepository;
    }

    public void setUser(Long userId) {
        this.userId = userId;
    }

    public void setContractId(Long id) {
        this.contractId = id;
    }

    public void setNewContract(String contractLogDto) {
        this.newContract = contractLogDto;
    }

    public void setOldContract(String contractLogDto) {
        this.oldContract = contractLogDto;
    }

    public void setLogActionEnum(LogActionEnum logActionEnum){
        this.logActionEnum = logActionEnum;
    }

    @Override
    public void run() {

        ObjectMapper mapper = new ObjectMapper();
//        ContractLogDto oldContractDto = new ContractLogDto(contract);

        // ContractLogDto newContractLog = new ContractLogDto(contract.updateInfo(newContract));

        String oldJson = null;
        try {
            oldJson = mapper.writeValueAsString(oldContract);
            String newJson = mapper.writeValueAsString(newContract);

            logService.register(ModuleEnum.CONTRACT, contractId, userId, logActionEnum,
                    jsonComparatorService.compare(oldContract, newContract, ModuleEnum.CONTRACT.toString()).toString());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}