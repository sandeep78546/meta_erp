package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.ContractOrderCodeSequence;

public interface ContractOrderCodeSequenceRepository extends JpaRepository<ContractOrderCodeSequence, Long> {

    @Query("""
            select c from ContractOrderCodeSequence c
            where c.year = :year""")
    ContractOrderCodeSequence findByYear(Integer year);

}
