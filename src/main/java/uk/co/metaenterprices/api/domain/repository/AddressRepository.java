package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Address;

public interface AddressRepository extends JpaRepository<Address, Long> {

    Page<Address> findAllByActiveTrue(Pageable pageable);
}
