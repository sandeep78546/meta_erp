package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.PaymentType;

import java.util.List;
import java.util.Optional;

public interface PaymentTypeRepository extends JpaRepository<PaymentType, Long> {
    List<PaymentType> findAllByActiveTrue();    
    Optional<PaymentType> findByIdAndActiveTrue(Long id);    

}
