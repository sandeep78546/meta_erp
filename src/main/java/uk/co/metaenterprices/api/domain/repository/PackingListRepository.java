package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import uk.co.metaenterprices.api.domain.PackingList;

import java.util.Optional;

public interface PackingListRepository extends JpaRepository<PackingList, Long> {

    Optional<PackingList> findOptionalById(Long id);

    @Query("SELECT COUNT(p) FROM Packlist p WHERE p.contract.id = :contractId")
    int countByContractId(@Param("contractId") Long contractId);
}
