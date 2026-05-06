package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import uk.co.metaenterprices.api.domain.PackType;

import java.util.List;
import java.util.Optional;

public interface PackTypeRepository extends JpaRepository<PackType, Long> {
    List<PackType> findAllByActiveTrue();    
    Optional<PackType> findByIdAndActiveTrue(Long id);    

}
