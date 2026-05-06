package uk.co.metaenterprices.api.application.mapper;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ContractDetailDto;

public class ContractMapper {
    
    public static Contract toObject(ContractDetailDto dto) {
        return new Contract();
    }
    
}
