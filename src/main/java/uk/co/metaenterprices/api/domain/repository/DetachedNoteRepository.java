package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.DetachedNote;

import java.util.List;
import java.util.Optional;

public interface DetachedNoteRepository extends JpaRepository<DetachedNote, Long> {

    List<DetachedNote> findAllByContractId(Long contractId);

    Optional<DetachedNote> findByGeneratedFileId(Long generatedFileId);
}


