package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.CreditDebitType;

import java.util.List;
import java.util.Optional;

public interface CreditDebitTypeRepository extends JpaRepository<CreditDebitType, Long> {
    List<CreditDebitType> findAllByActiveTrue();
    Optional<CreditDebitType> findByIdAndActiveTrue(Long id);

}
