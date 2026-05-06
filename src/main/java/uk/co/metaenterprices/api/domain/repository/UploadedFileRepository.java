package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.UploadedFile;
import java.util.List;

public interface UploadedFileRepository extends JpaRepository<UploadedFile, Long> {
    List<UploadedFile> findByContract_Id(Long contractId);

}
