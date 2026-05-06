package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Offer;

import java.util.List;
import java.util.Optional;

public interface OfferRepository extends JpaRepository<Offer, Long> {

    List<Offer> findAllByActiveTrue();
    Optional<Offer> findByIdAndActiveTrue(Long id);

    @Query("""
            select o from Offer o
            where o.subject like %:text%
            or o.orderCode like %:text%
            """)
    List<Offer> searchByDescriptionOrderCode(String text);

}
