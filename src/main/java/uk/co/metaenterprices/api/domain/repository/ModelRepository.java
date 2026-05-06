package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Model;

public interface ModelRepository extends JpaRepository<Model, Long> {
    Page<Model> findAllByActiveTrue(Pageable pageable);

    @Query("""
            select m from Model m
            where m.active = true
            and m.id = :modelId
            """)
    Model findWithStagesAndContractsByActiveTrue(Long modelId);

}
