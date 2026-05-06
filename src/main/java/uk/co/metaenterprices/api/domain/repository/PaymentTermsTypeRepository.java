package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.PaymentTermsType;

import java.util.List;
import java.util.Optional;

public interface PaymentTermsTypeRepository extends JpaRepository<PaymentTermsType, Long> {
    List<PaymentTermsType> findAllByActiveTrue();    
    Optional<PaymentTermsType> findByIdAndActiveTrue(Long id);    

}
