package uk.co.metaenterprices.api.application.validation;

import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ValidationResponseDto;

 public interface Validation {
     
    ValidationResponseDto validate(Contract contract);
    
}
