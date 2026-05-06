package uk.co.metaenterprices.api.application.keysolver;

import org.springframework.stereotype.Component;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;

@Component
public class SolverFactoryImpl implements SolverFactory {
    
    private final GeneralSolver generalSolver;
    private final CommercialInvoiceSolver commercialInvoiceSolver;
    private final PurchaseOrderSolver purchaseOrderSolver;
    private final ContractOfSalesSolver contractOfSalesSolver;
    private final ExportLiabilitySolver exportLiabilitySolver;
    private final SpecimenContractSolver specimenContractSolver;
    private final ProformaInvoiceSolver proformaInvoiceSolver;
    private final TransportOrderSolver transportOrderSolver;
    private final PackinglistSolver packinglistSolver;
    private final OfferSolver offerSolver;
    private final DeliveryNoteSolver deliveryNoteSolver;
    private final PsicSolver psicSolver;
    private final CreditNoteSolver creditNoteSolver;
    private final DebitNoteSolver debitNoteSolver;


    public SolverFactoryImpl(CommercialInvoiceSolver commercialInvoiceSolver,
                             PurchaseOrderSolver purchaseOrderSolver,
                             ContractOfSalesSolver contractOfSalesSolver,
                             ExportLiabilitySolver exportLiabilitySolver,
                             SpecimenContractSolver specimenContractSolver,
                             ProformaInvoiceSolver proformaInvoiceSolver,
                             TransportOrderSolver transportOrderSolver,
                             PackinglistSolver packinglistSolver,
                             OfferSolver offerSolver,
                             DeliveryNoteSolver deliveryNoteSolver,
                             PsicSolver psicSolver,
                             CreditNoteSolver creditNoteSolver,
                             DebitNoteSolver debitNoteSolver,
                             GeneralSolver generalSolver) {
        
        this.commercialInvoiceSolver = commercialInvoiceSolver;
        this.purchaseOrderSolver = purchaseOrderSolver;
        this.contractOfSalesSolver = contractOfSalesSolver;
        this.exportLiabilitySolver = exportLiabilitySolver;
        this.specimenContractSolver = specimenContractSolver;
        this.proformaInvoiceSolver = proformaInvoiceSolver;
        this.transportOrderSolver = transportOrderSolver;
        this.packinglistSolver = packinglistSolver;
        this.offerSolver = offerSolver;
        this.deliveryNoteSolver = deliveryNoteSolver;
        this.psicSolver = psicSolver;
        this.creditNoteSolver = creditNoteSolver;
        this.debitNoteSolver = debitNoteSolver;
        this.generalSolver = generalSolver;
    }
    
    
    public Solver create(TemplateTypeEnum type) {
        return switch (type) {
            case COMMERCIAL_INVOICE -> commercialInvoiceSolver;
            case PURCHASE_ORDER -> purchaseOrderSolver;
            case CONTRACT_OF_SALES -> contractOfSalesSolver;
            case EXPORT_LIABILITY -> exportLiabilitySolver;
            case SPECIMEN_CONTRACT -> specimenContractSolver;    
            case PROFORMA_INVOICE -> proformaInvoiceSolver;
            case PACKING_LIST -> packinglistSolver;
            case TRANSPORT_ORDER -> transportOrderSolver;
            case PSIC -> psicSolver;
            case CREDIT_NOTE -> creditNoteSolver;
            case DEBIT_NOTE -> debitNoteSolver;
            case OFFER -> offerSolver;
            case DELIVERY_NOTE -> deliveryNoteSolver;
            default -> generalSolver;
        };
    } 
    
}