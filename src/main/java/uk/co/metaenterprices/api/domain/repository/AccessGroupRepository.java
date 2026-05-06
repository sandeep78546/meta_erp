package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.AccessGroup;

public interface AccessGroupRepository extends JpaRepository<AccessGroup, Long> {

    Page<AccessGroup> findAllByActiveTrue(Pageable pageable);

}
