package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.ProductContract;

public interface ProductContractRepository extends JpaRepository<ProductContract, Long> {

    Page<ProductContract> findAllByActiveTrue(Pageable pageable);

}
