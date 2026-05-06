package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.persistence.EntityNotFoundException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.ContractBoardDto;
import uk.co.metaenterprices.api.domain.dto.ContractSearchDto;
import uk.co.metaenterprices.api.domain.enumarated.AssociationStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractStatusEnum;
import uk.co.metaenterprices.api.domain.enumarated.ContractTypeEnum;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.CompanyRepository;
import uk.co.metaenterprices.api.domain.repository.ContactRepository;
import uk.co.metaenterprices.api.domain.repository.DealProductRepository;
import uk.co.metaenterprices.api.domain.repository.UserRepository;

import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@Service
public class ModelService {

    private final ContactRepository contactRepository;

    private final UserRepository userRepository;

    private final CompanyRepository companyRepository;

    private final DealProductRepository dealProductRepository;

    private final ContractService contractService;

    private static final Logger log = LoggerFactory.getLogger(ActionService.class);
    
    
    public ModelService(ContactRepository contactRepository,
                        UserRepository userRepository,
                        CompanyRepository companyRepository,
                        ContractService contractService,
                        DealProductRepository dealProductRepository) {
        this.contactRepository = contactRepository;
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.contractService = contractService;
        this.dealProductRepository = dealProductRepository;
    }

    public JSONObject buildModelJson(Model model, User user, List<ContractBoardDto> contracts) throws Exception {
        log.info("= = = Start building Model JSON = = =");
        log.info("Building JSON model with model ID: {}", model.getId());
        log.info("Building JSON model with user ID: {}", user.getId());

        ObjectMapper mapper = new ObjectMapper();
        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
        boolean hasBalance = true;

        JSONObject modelJson = new JSONObject();

        List<Long> userCompanies = new ArrayList<>();

//        log.info("Gathering user permisions on companies");

        for (Permission p : user.getPermissions()) {
            for (Access a : p.getAccessGroup().getAccessList()) {
                if (a.getModule().equals(ModuleEnum.CONTRACT) /*&& a.getAccessType().equals(AccessTypeEnum.FULL)*/){
                    userCompanies.add(p.getCompany().getId());
                }
            }
        }

        List<User> users = userRepository.findAll();

        // log.info("User permisions on companies gathered");
        if (model != null) {

            JSONArray stagesJsonArray = new JSONArray();

            for (Stage s : model.getStages()) {
//                log.info("Stage model {}", model.description);

                JSONArray contractsJsonArray = new JSONArray();

                // for (Contract c : s.getContracts().stream().filter(c -> c.getStatus().equals(ContractStatusEnum.OPEN)).toList()) {
                for (ContractBoardDto c : contracts) {

                    if (c.stageContractId().equals(s.getId())) {

                        if (c.purchase() !=null && !userCompanies.contains(c.purchase().metaCompanyId())) {
                            continue;
                        }

                        if (c.sale() !=null && !userCompanies.contains(c.sale().metaCompanyId())) {
                            continue;
                        }

                        JSONObject buyerContractJson = new JSONObject();

                        if (c.purchase() != null) {

                            Contact buyerContact = c.purchase().contact();
                            buyerContractJson.put("contactId", buyerContact.getId());
                            buyerContractJson.put("contactName", buyerContact.getName());
                            buyerContractJson.put("paymentStatus", c.purchase().paymentStatus());
                        }

                        JSONObject sellerContractJson = new JSONObject();

                        if (c.sale() != null) {
//                            log.info("SALE found. Setting info from SALE");
                            Contact sellerContact = c.sale().contact();
                            sellerContractJson.put("contactId", sellerContact.getId());
                            sellerContractJson.put("contactName", sellerContact.getName());
                            sellerContractJson.put("paymentStatus", c.sale().paymentStatus());
                        }

                        JSONObject contractJson = new JSONObject();

//                        log.info("Setting CONTRACT attributes");

                        contractJson.put("id", c.id());
                        contractJson.put("type", c.type());
                        contractJson.put("orderCode", c.orderCode());
                        contractJson.put("description", c.description());
                        contractJson.put("dueDate", c.dueDate());
                        contractJson.put("status", ContractStatusEnum.OPEN);

//                        JSONArray tagsJsonArray = new JSONArray();

                        // Company metaCompany = chooseMetaCompany(c);
                        if (c.purchase() != null) {
                            contractJson.put("purchaseCompany", c.purchase().metaCompanyId());
                            contractJson.put("purchaseCompanyName", c.purchase().metaCompanyName());
                        } else if (c.sale() != null){
                            contractJson.put("purchaseCompany", c.sale().metaCompanyId());
                            contractJson.put("purchaseCompanyName", c.sale().metaCompanyName());
                        } else {
                            contractJson.put("purchaseCompany", JSONObject.NULL );
                            contractJson.put("purchaseCompanyName", JSONObject.NULL );
                            contractJson.put("saleCompany", JSONObject.NULL );
                            contractJson.put("saleCompanyName", JSONObject.NULL );
                        }

                        if(c.sale() != null && c.sale().metaCompanyId() != null){
                            contractJson.put("saleCompany", c.sale().metaCompanyId() );
                            contractJson.put("saleCompanyName", c.sale().metaCompanyName());
                        }

                        contractJson.put("buyerContract", buyerContractJson);
                        contractJson.put("sellerContract", sellerContractJson);
                        contractJson.put("associationStatus", getAssociationStatus(c));
//                        log.info("Setting COMMENTS");

                        contractJson.put("comments", c.sizeOfComments());

                        contractsJsonArray.put(contractJson);
                    }
                }

                JSONObject stageJson = new JSONObject();

                stageJson.put("id", s.getId());
                stageJson.put("description", s.getDescription());
                stageJson.put("type", s.getType());
                stageJson.put("position", s.getPosition());
                stageJson.put("version", s.getVersion());
                stageJson.put("active", s.getActive());

                JSONArray stageActionsJsonArray = new JSONArray();

                for (StageAction a : s.getStageActions()) {
                    JSONObject stageActionJson = new JSONObject(ow.writeValueAsString(a));
                    stageActionsJsonArray.put(stageActionJson);
                }

                // stageJson.put("stageActions", stageActionsJsonArray);

                stageJson.put("contracts", contractsJsonArray);

                stagesJsonArray.put(stageJson);
            }

            modelJson.put("id", model.getId());
            modelJson.put("description", model.getDescription());
            modelJson.put("stages", stagesJsonArray);
            modelJson.put("version", model.getVersion());
            modelJson.put("active", model.getActive());

        } else {
            throw new EntityNotFoundException();
        }
        log.info("= = = Finished building Model JSON = = =");

        return modelJson;
    }

//    public JSONObject buildModelJson(Model model, User user) throws Exception {
//
//        log.info("= = = Start building Model JSON = = =");
//
//        log.info("Building JSON model with model ID: {}", model.getId());
//        log.info("Building JSON model with user ID: {}", user.getId());
//
//        ObjectMapper mapper = new ObjectMapper();
//        mapper.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
//        ObjectWriter ow = mapper.writer().withDefaultPrettyPrinter();
//        boolean hasBalance = true;
//
//        JSONObject modelJson = new JSONObject();
//
//        List<Long> userCompanies = new ArrayList<>();
//
//        log.info("Gathering user permisions on companies");
//
//        for (Permission p : user.getPermissions()) {
//            for (Access a : p.getAccessGroup().getAccessList()) {
//                if (a.getModule().equals(ModuleEnum.CONTRACT) /*&& a.getAccessType().equals(AccessTypeEnum.FULL)*/){
//                    userCompanies.add(p.getCompany().getId());
//                }
//            }
//        }
//
//        log.info("User permisions on companies gathered");
//
//        if (model != null) {
//
//            JSONArray stagesJsonArray = new JSONArray();
//
//            for (Stage s : model.getStages()) {
//
//                log.info("Stage model {}", model.description);
//
//                JSONArray contractsJsonArray = new JSONArray();
//
//                for (Contract c : s.getContracts().stream().filter(c -> c.getStatus().equals(ContractStatusEnum.OPEN)).toList()) {
//
//                    log.info("Contract ID: {}", c.getId());
//
//                    if (c.getStageContractId().equals(s.getId())) {
//
//                        JSONObject buyerContractJson = new JSONObject();
//
//                        if (c.getPurchase() != null) {
//                            log.info("PURCHASE found. Setting info from PURCHASE ");
//
//                            Contact buyerContact = c.getPurchase().getContact();
//
//                            buyerContractJson.put("id", c.getPurchase().getMetaCompany().getId());
//                            buyerContractJson.put("contactId", buyerContact.getId());
//                            buyerContractJson.put("contactName", buyerContact.getName());
//                            buyerContractJson.put("paymentStatus", c.getPurchase().getPaymentStatus());
//                        }
//
//                        JSONObject sellerContractJson = new JSONObject();
//
//                        if (c.getSale() != null) {
//                            log.info("SALE found. Setting info from SALE");
//
//                            Contact sellerContact = c.getSale().getContact();
//
//                            sellerContractJson.put("id", c.getSale().getMetaCompany().getId());
//                            sellerContractJson.put("contactId", sellerContact.getId());
//                            sellerContractJson.put("contactName", sellerContact.getName());
//                            sellerContractJson.put("paymentStatus", c.getSale().getPaymentStatus());
//                        }
//
//                        JSONObject contractJson = new JSONObject();
//
//                        log.info("Setting CONTRACT attibutes");
//
//                        contractJson.put("id", c.getId());
//                        contractJson.put("type", c.getType());
//                        contractJson.put("orderCode", c.getOrderCode());
//                        contractJson.put("description", c.getDescription());
//                        contractJson.put("dueDate", c.getDueDate().toEpochSecond(ZoneOffset.UTC));
//
//                        JSONArray tagsJsonArray = new JSONArray();
//
//                        log.info("Setting TAGS");
//
//                        for (String t : c.getTags()) {
//                            tagsJsonArray.put(new JSONObject(t));
//                        }
//
//                        contractJson.put("tags", tagsJsonArray);
//
//                        log.info("Choosing META Company");
//
//                        Company metaCompany = chooseMetaCompany(c);
//
//                        contractJson.put("purchaseCompany", metaCompany.getId());
//                        contractJson.put("purchaseCompanyName", metaCompany.getName());
//
//                        if(c.getSale() != null && c.getSale().getMetaCompany() != null){
//                            contractJson.put("saleCompany", c.getSale().getMetaCompany().getId() );
//                            contractJson.put("saleCompanyName", c.getSale().getMetaCompany().getName() );
//                        } else {
//                            contractJson.put("saleCompany", JSONObject.NULL );
//                            contractJson.put("saleCompanyName", JSONObject.NULL );
//                        }
//
//                        contractJson.put("buyerContract", buyerContractJson);
//                        contractJson.put("sellerContract", sellerContractJson);
//
//                        log.info("Setting COMMENTS");
//
//                        JSONArray commentsJsonArray = new JSONArray();
//
//                        for (Comment cm : c.getComments()) {
//                            JSONObject commentJson = new JSONObject(ow.writeValueAsString(cm));
//                            commentsJsonArray.put(commentJson);
//                        }
//
//                        contractJson.put("comments", commentsJsonArray);
//
//                        log.info("Setting MEMBERS");
//
//                        JSONArray membersJsonArray = new JSONArray();
//
//                        for (Long l : c.getMemberIds()) {
//
//                            var member = userRepository.getReferenceById(l);
//
//                            JSONObject memberJson = new JSONObject();
//
//                            memberJson.put("id", member.getId());
//                            memberJson.put("displayName", member.getDisplayName());
//                            memberJson.put("photoUrl", member.getPhotoUrl());
//
//                            membersJsonArray.put(memberJson);
//
//                        }
//
//                        contractJson.put("members", membersJsonArray);
//
//                        log.info("Setting CHECKLISTS");
//
//                        JSONArray checkListsJsonArray = new JSONArray();
//
//                        for (Checklist cl : c.getChecklists()) {
//                            JSONObject checkListJson = new JSONObject(ow.writeValueAsString(cl));
//                            checkListsJsonArray.put(checkListJson);
//                        }
//
//                        contractJson.put("checklists", checkListsJsonArray);
//                        contractJson.put("status", c.getStatus());
//                        contractJson.put("associationStatus", c.getAssociationStatus());
//
//                        if (userCompanies.containsAll(c.getMetaCompaniesIds())) {
//                            contractsJsonArray.put(contractJson);
//                        }
//
//                        if (c.getType().equals(ContractTypeEnum.BUY)) {
//                            hasBalance = true;
//                            for (DealProduct p: c.getPurchase().getProducts()) {
//                                if (!contractService.hasBalance(p, c)) {
//                                    hasBalance = false;
//                                    break;
//                                }//if
//                            }//for
//
//                            contractJson.put("hasBalance", hasBalance);
//                        }//if
//                    }
//                }
//
//
//                JSONObject stageJson = new JSONObject();
//
//                stageJson.put("id", s.getId());
//                stageJson.put("description", s.getDescription());
//                stageJson.put("type", s.getType());
//                stageJson.put("position", s.getPosition());
//                stageJson.put("version", s.getVersion());
//                stageJson.put("active", s.getActive());
//
//                JSONArray stageActionsJsonArray = new JSONArray();
//
//                for (StageAction a : s.getStageActions()) {
//                    JSONObject stageActionJson = new JSONObject(ow.writeValueAsString(a));
//                    stageActionsJsonArray.put(stageActionJson);
//                }
//
//                // stageJson.put("stageActions", stageActionsJsonArray);
//
//                stageJson.put("contracts", contractsJsonArray);
//
//                stagesJsonArray.put(stageJson);
//            }
//
//            modelJson.put("id", model.getId());
//            modelJson.put("description", model.getDescription());
//            modelJson.put("stages", stagesJsonArray);
//            modelJson.put("version", model.getVersion());
//            modelJson.put("active", model.getActive());
//
//        } else {
//            throw new EntityNotFoundException();
//        }
//
//        log.info("= = = Finished building Model JSON = = =");
//
//        return modelJson;
//    }


    private AssociationStatusEnum getAssociationStatus(ContractBoardDto contract) {
        if (!contract.type().equals(ContractTypeEnum.SELL)) {
            return AssociationStatusEnum.NOT_APPLY;
        } // if

        if (contract.sale() == null || contract.sale().products() == null) {
            return AssociationStatusEnum.PENDING;
        } // if

        int totalProducts = contract.sale().products().size();
        long totalAssociatedProducts = contract.sale().products().stream()
                .filter(dp -> dp.getAssociatedContractId() != null).count();

        if (totalProducts == totalAssociatedProducts) {
            return AssociationStatusEnum.COMPLETE;
        } else {
            if (totalAssociatedProducts == 0) {
                return AssociationStatusEnum.PENDING;
            } else {
                return AssociationStatusEnum.PARTIAL;
            }
        }
    }

//    private boolean hasBalance(DealProduct dealProduct, ContractBoardDto contract) throws Exception {
//        double reservedAmount = reservedAmount(dealProduct, contract.id());
//        log.info("Reserved amount {}", reservedAmount);
//
//        log.info("Checking if the product {} exists in the necessary amount", dealProduct.getProduct().getId());
//
//        double totalQuantity = contract.purchase().products().stream()
//                .filter(dp -> dp.getProduct().equals(dealProduct.getProduct()))
//                .findFirst().get().getQuantity();
//
//        log.info("Total quantity from Purchase {}", totalQuantity);
//        log.info("Deal Product quantity {}", dealProduct.getQuantity());
//
//        return totalQuantity >= (dealProduct.getQuantity() + reservedAmount);
//    }
//
//    private double reservedAmount(DealProduct dealProduct, Long contractId) throws Exception {
//        log.info("Inspecting contract previous active associations");
//        log.info("Contract ID: " + contractId);
//        log.info("Product ID: " + dealProduct.getProduct().getId());
//
//        List<DealProduct> dealProducts = dealProductRepository.listDealProductsAssociated(contractId);
//        dealProducts = dealProducts.stream()
//                .filter(dp -> dp.getProduct().getId().equals(dealProduct.getProduct().getId())).toList();
//        if (dealProduct.getId() != null) {
//            // Removes self DealProduct association in the case of a contract update
//            dealProducts = dealProducts.stream().filter(dp -> !dp.getId().equals(dealProduct.getId())).toList();
//        } // if
//        log.info("Previous active associations inspected");
//        log.info("Previous associations: " + dealProducts.size());
//
//        return dealProducts.stream().mapToDouble(q -> q.getQuantity()).sum();
//    }

}
