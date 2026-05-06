package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.Representative;

import java.util.List;

public interface RepresentativeRepository extends JpaRepository<Representative, Long>{
    List<Representative> findByNameContaining(String text);
}