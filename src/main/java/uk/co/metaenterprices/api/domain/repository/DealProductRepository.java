package uk.co.metaenterprices.api.domain.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import uk.co.metaenterprices.api.domain.DealProduct;

import java.util.List;

public interface DealProductRepository extends JpaRepository<DealProduct, Long> {

    List<DealProduct> findByAssociatedContractId(Long associatedContractId);

    @Query(value = """
                    select distinct dp.*
                    from deal_product dp, contracts c, deal_products d, deal dl
                    where  dp.id = d.products_id
                    and dl.id = d.deal_id
                    and c.sale_id = dl.id
                    and  c.status <> 'CANCELLED'
                    and dp.associated_contract_id = ?1
                    """, nativeQuery = true )
    List<DealProduct> listDealProductsAssociated(Long associatedContractId);

    @Query(value = """
                    select distinct dp.*
                    from deal_product dp, contracts c, deal_products d, deal dl
                    where  dp.id = d.products_id
                    and dl.id = d.deal_id
                    and c.sale_id = dl.id
                    and c.status <> 'CANCELLED'
                    and dp.associated_contract_id = ?1
                    """, nativeQuery = true )
    List<DealProduct> listDealProductsAssociatedWithPurchaseContract(Long purchaseContractId);


    @Query(value = """
                    select distinct dp.*
                    from deal_product dp, contracts c, deal_products d, deal dl
                    where  dp.id = d.products_id
                    and dl.id = d.deal_id
                    and c.sale_id = dl.id
                    and c.status = 'CLOSED'
                    and dp.associated_contract_id = ?1
                    """, nativeQuery = true )
    List<DealProduct> listClosedDealProductsAssociated(Long contractId);
}
