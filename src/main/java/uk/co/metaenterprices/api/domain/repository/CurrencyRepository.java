package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Currency;

import java.util.List;
import java.util.Optional;

public interface CurrencyRepository extends JpaRepository<Currency, Long> {
    
    List<Currency> findAllByActiveTrue();    
    Page<Currency> findAllCurrenciesByActiveTrue(Pageable pageable);
    Optional<Currency> findByIdAndActiveTrue(Long id);
    
}
