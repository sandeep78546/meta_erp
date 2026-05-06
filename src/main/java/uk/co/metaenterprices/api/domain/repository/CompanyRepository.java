package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Company;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Page<Company> findAllByActiveTrue(Pageable pageable);

    @Query("SELECT c.salesInvoiceNumber FROM Company c WHERE c.id = :companyId ORDER BY c.salesInvoiceNumber DESC LIMIT 1")
    String findLastSalesInvoiceNumber(Long companyId);

}

