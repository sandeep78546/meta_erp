package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Archive;

public interface ArchiveRepository extends JpaRepository<Archive, Long> {


}
