package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.dto.ContractBoardDto;
import uk.co.metaenterprices.api.domain.dto.ContractSearchDto;
import uk.co.metaenterprices.api.domain.dto.DealSearchDto;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;

import java.time.LocalDateTime;
import java.util.List;

public interface ContractRepository extends JpaRepository<Contract, Long> {
    Page<Contract> findAllByActiveTrue(Pageable pageable);

    @Query("""
            select c from Contract c
            left join c.purchase.products dp
            where c.status = 'OPEN'
            and c.type = 'BUY'
            and :productId = dp.product.id
            and c.orderCode != null
            """)
    List<Contract> findAllPurchaseContractByDealProductId(Long productId);

    @Query("""
            select c from Contract c
            left join c.purchase.products dp
            where c.status = 'OPEN'
            and c.type = 'BUY'
            and :productId = dp.product.id
            and c.stageContractId != :stageId
            and c.orderCode != null
            """)
    List<Contract> findAllPurchaseContractNotInDraftByDealProductId(Long productId, Long stageId);

    @Query("""
            SELECT c FROM Contract c
            WHERE c.status = 'OPEN'
            AND c.type = 'SELL'
            AND EXISTS (
                SELECT 1 FROM c.sale.products dp
                WHERE dp.product.id = :productId
            )
            """)
    List<Contract> findContractsWithPendingAssociation(Long productId);

    @Query("""
            select c from Contract c
            where c.type = 'SELL'
            and c.status = 'OPEN'
             AND EXISTS (
                    SELECT 1 FROM c.sale.products dp
                    WHERE dp.associatedContractId = :id
                )
            """)
    List<Contract> findAllSellerContractByAssociatedContractId(Long id);

    List<Contract> findAllByStatus(ContractStatusEnum status);

    @Query("SELECT c FROM Contract c WHERE " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:purchase IS NULL OR c.purchase.id = :purchase) AND " +
            "(:sale IS NULL OR c.sale.id = :sale) AND " +
            "(:startDate IS NULL OR c. dueDate >= :startDate) AND " +
            "(:endDate IS NULL OR c.dueDate <= :endDate) AND " +
            "(:type IS NULL OR c.type = :type)")
    List<Contract> listByCriteria(ContractStatusEnum status, LocalDateTime startDate, LocalDateTime endDate, ContractTypeEnum type, Long purchase, Long sale);

    @Query("""
            select c from Contract c
            where c.description like %:text%
            or c.orderCode like %:text%
            or c.proformaInvoiceNumberFormatted like %:text%
            or c.commercialInvoiceNumberFormatted like %:text%
            """)
    List<Contract> searchByDescriptionOrderCode(String text);


    @Query("""
            select c from Contract c
            where c.status = :status
            and c.type = :type
            """)
    List<Contract> findOrderAssociationCandidates(ContractStatusEnum status, ContractTypeEnum type);

    @Query("SELECT c.salesInvoiceNumber FROM Contract c ORDER BY c.salesInvoiceNumber DESC LIMIT 1")
    String findLastSalesInvoiceNumber();

    @Query("""
            select c from Contract c
              where c.sale.contact.name like %:text%
              union all
              select c from Contract c
              where c.purchase.contact.name like %:text%
              """)
    List<Contract> searchByDealName(String text);

    @Query("""
            select c from Contract c
              where c.sale.contact.name like %:text%
              union all
              select c from Contract c
              where c.status = :status and (c.purchase.metaCompany.id in :ids)
              """)
    List<Contract> findContractsByCompanyIdsAndStatus(ContractStatusEnum status, List<Long> ids);

    @Query("SELECT new uk.co.metaenterprices.api.domain.dto.ContractBoardDto(c.id," +
            " c.description, c.orderCode, p, s, c.stageContractId, c.type, c.dueDate, SIZE(c.comments)) " +
            " FROM Contract c LEFT JOIN c.purchase p LEFT JOIN c.sale s " +
            " WHERE c.status = :status" )
    List<ContractBoardDto> findOpenContractsFastest(ContractStatusEnum status);

}
