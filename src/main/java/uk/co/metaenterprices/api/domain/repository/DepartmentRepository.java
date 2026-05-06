package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Department;
import uk.co.metaenterprices.api.domain.Type;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    Page<Type> findAllByActiveTrue(Pageable pageable);


}
