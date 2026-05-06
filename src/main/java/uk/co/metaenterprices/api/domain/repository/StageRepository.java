package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Stage;

import java.util.Optional;

public interface StageRepository extends JpaRepository<Stage, Long> {
    Page<Stage> findAllByActiveTrue(Pageable pageable);

    Optional<Stage> findByActiveTrueAndPositionEquals(Long position);
}
