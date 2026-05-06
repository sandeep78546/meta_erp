package uk.co.metaenterprices.api.infra.log;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;

import java.util.List;
import java.util.Optional;

public interface LogRepository extends JpaRepository<Log, Long> {

    @Query("""
            select l from Log l
            """)
    List<Log> findAllLogs();


    @Query("""
            select l from Log l
            where l.module = :module
            and l.dataId = :dataId
            """)
    List<Log> findByModuleAndDataId(ModuleEnum module, Long dataId);

    Optional<Log> findById(Long id);

    Long countLogsByModuleAndDataId(ModuleEnum module, Long dataId);

}
