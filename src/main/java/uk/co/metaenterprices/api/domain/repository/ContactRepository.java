package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Contact;

import java.util.List;

public interface ContactRepository extends JpaRepository<Contact, Long> {

    Page<Contact> findAllByActiveTrue(Pageable pageable);

    @Query("""
            select c from Contact c
            join c.addresses a
            join a.representatives r
            where (c.name like %:text%
            or c.codeMeta like %:text%
            or c.vat like %:text%
            or c.registration like %:text%
            or r.name like %:text%) and c.active = true
            """)
    List<Contact> searchByNameCodeVatRegistration(String text);

    @Query("""
            select c from Contact c
            left join c.addresses a
            left join a.representatives r
            where (c.name like %:text%
            or c.codeMeta like %:text%
            or c.vat like %:text%
            or c.registration like %:text%
            or r.name like %:text%) and c.active = true
            """)
    Page<Contact> searchWithFilter(Pageable pageable, String text);

    @Query("""
            select c from Contact c
            left join c.addresses a
            left join a.representatives r
            where c.name like %:text% and c.active = true
            """)
    Page<Contact> searchByName(Pageable pageable, String text);
}
