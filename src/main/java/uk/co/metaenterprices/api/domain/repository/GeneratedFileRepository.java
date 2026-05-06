package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.GeneratedFile;

public interface GeneratedFileRepository extends JpaRepository<GeneratedFile, Long> {

    @Query("""
            select g from GeneratedFile g
            where g.name = :type
            and g.contract.id = :contractId
            """)
    GeneratedFile getByTypeAndContractId(String type, Long contractId);

    @Query("""
            select g from GeneratedFile g
            where g.name = :type
            and g.contract.id = :contractId
            and g.generatedTypeId = :generatedTypeId
            """)
    GeneratedFile getByTypeAndContractIdAndGeneratedTypeId(String type, Long contractId, Long generatedTypeId);

    @Query("""
            select g from GeneratedFile g
            where g.name = :type
            and g.contract.id = :contractId
            and g.packingListId = :packingListId
            """)
    GeneratedFile getByTypeAndContractIdAndPackingListId(String type, Long contractId, Long packingListId);


    @Query("""
            select g from GeneratedFile g
            where g.name = :type
            and g.offer.id = :offerId
            """)
    GeneratedFile getByTypeAndOfferId(String type, Long offerId);

    GeneratedFile findByName(String name);
}
