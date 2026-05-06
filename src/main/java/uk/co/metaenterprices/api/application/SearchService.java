package uk.co.metaenterprices.api.application;

import lombok.SneakyThrows;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.*;
import uk.co.metaenterprices.api.domain.dto.ContactSearchDto;
import uk.co.metaenterprices.api.domain.dto.ContractSearchDto;
import uk.co.metaenterprices.api.domain.dto.ProductSearchDto;
import uk.co.metaenterprices.api.domain.dto.RepresentativeSearchDto;
import uk.co.metaenterprices.api.domain.repository.*;

import java.util.List;

@Service
public class SearchService {

    private final ProductRepository productRepository;
    private final ContactRepository contactRepository;
    private final ContractRepository contractRepository;
    private final RepresentativeRepository representativeRepository;

    private final OfferRepository offerRepository;

    private static final Logger log = LoggerFactory.getLogger(ProcessDocumentService.class);

    public SearchService(ProductRepository productRepository,
                         ContactRepository contactRepository,
                         ContractRepository contractRepository,
                         RepresentativeRepository representativeRepository,
                         OfferRepository offerRepository) {

        this.productRepository = productRepository;
        this.contactRepository = contactRepository;
        this.contractRepository = contractRepository;
        this.representativeRepository = representativeRepository;
        this.offerRepository = offerRepository;
    }


    public List<ProductSearchDto> findProductByCodeName(String name) {
        List<Product> products = productRepository.searchByCodeName(name);
        return products.stream().map(ProductSearchDto::new).toList();
    }


    public List<ContactSearchDto> findByNameCodeVatRegistration(String text) {
        List<Contact> contacts = contactRepository.searchByNameCodeVatRegistration(text);
        return contacts.stream().map(ContactSearchDto::new).toList();
    }

    public List<ContractSearchDto> findByDescriptionOrderCode(String text) {
        List<Contract> contracts = contractRepository.searchByDescriptionOrderCode(text);
        return contracts.stream().map(ContractSearchDto::new).toList();
    }

    public List<ContractSearchDto> findContractByDealName(String text) {
        List<Contract> contracts = contractRepository.searchByDealName(text);
        return contracts.stream().map(ContractSearchDto::new).toList();
    }

    public List<RepresentativeSearchDto> findByName(String text) {
        List<Representative> representatives = representativeRepository.findByNameContaining(text);
        return representatives.stream().map(RepresentativeSearchDto::new).toList();
    }

    public List<Offer> findOffersByDescriptionOrderCode(String text) {
        List<Offer> offers = offerRepository.searchByDescriptionOrderCode(text);
        return offers;
    }

    public String performSearch(String searchString) {
        log.info("Starting SEARCH procedure");

        JSONObject searchResult = new JSONObject();

        log.info("Searching for products");
        JSONArray products = productSearchResult(searchString);
        log.info("Search for products finished. Found {} products", products.length());

        log.info("Searching for contacts");
        JSONArray contacts = contactSearchResult(searchString);
        log.info("Search for contacts finished. Found {} contacts", contacts.length());

        log.info("Searching for contracts");
        JSONArray contracts = contractSearchResult(searchString);
        log.info("Search for contracts finished. Found {} contracts", contracts.length());

        log.info("Searching for representatives");
        JSONArray representatives = representativeSearchResult(searchString);
        log.info("Search for representatives finished. Found {} representatives", representatives.length());

        log.info("Searching for offers");
        JSONArray offers = offerSearchResult(searchString);
        log.info("Search for offers finished. Found {} offers", offers.length());

        JSONArray contractsByDealName = contractSearchByDealName(searchString);

        searchResult.put("products", products);
        searchResult.put("contacts", contacts);
        searchResult.put("contracts", contracts);
        searchResult.put("representatives", representatives);
        searchResult.put("offers", offers);
        searchResult.put("contractsWithDeal", contractsByDealName);

        log.info("Finishing SEARCH procedure");
        return searchResult.toString();
    }


    @SneakyThrows
    private JSONArray productSearchResult(String searchString) {
        JSONArray productList = new JSONArray();
        JSONObject jsonObject;
        List<ProductSearchDto> products = findProductByCodeName(searchString).stream().limit(20l).toList();

        for (ProductSearchDto dto : products) {
            jsonObject = new JSONObject()
                    .put("id", dto.id())
                    .put("name", dto.name())
                    .put("symbol", dto.symbol())
                    .put("code", dto.code() == null ? "" : dto.code());

            productList.put(jsonObject);
        }//for

        return (productList);

    }

    @SneakyThrows
    private JSONArray contactSearchResult(String searchString) {
        JSONArray contactList = new JSONArray();
        JSONObject jsonObject;
        List<ContactSearchDto> contacts = findByNameCodeVatRegistration(searchString).stream().limit(20l).toList();

        for (ContactSearchDto dto : contacts) {
            jsonObject = new JSONObject()
                    .put("id", dto.id())
                    .put("name", dto.name())
                    .put("codeMeta", dto.codeMeta())
                    .put("registration", dto.registration())
                    .put("vat", dto.vat());

            contactList.put(jsonObject);
        }//for

        return (contactList);

    }

    @SneakyThrows
    private JSONArray contractSearchResult(String searchString) {
        JSONArray contractList = new JSONArray();
        JSONObject jsonObject;
        List<ContractSearchDto> contracts = findByDescriptionOrderCode(searchString).stream().limit(20l).toList();

        for (ContractSearchDto dto : contracts) {
            jsonObject = new JSONObject()
                    .put("id", dto.id())
                    .put("description", dto.description())
                    .put("orderCode", dto.orderCode());

            contractList.put(jsonObject);
        }//for

        return (contractList);

    }

    @SneakyThrows
    private JSONArray contractSearchByDealName(String searchString) {
        JSONArray contractList = new JSONArray();
        JSONObject jsonObject;
        List<ContractSearchDto> contracts = findContractByDealName(searchString).stream().limit(20l).toList();

        for (ContractSearchDto dto : contracts) {
            jsonObject = new JSONObject()
                    .put("id", dto.id())
                    .put("description", dto.description())
                    .put("orderCode", dto.orderCode())
                    .put("sale", dto.sale() != null ? dto.sale().contact().getName() : null)
                    .put("purchase", dto.purchase() != null ? dto.purchase().contact().getName() : null);

            contractList.put(jsonObject);
        }//for

        return (contractList);

    }


    @SneakyThrows
    private JSONArray representativeSearchResult(String searchString) {
        JSONArray representativeList = new JSONArray();
        JSONObject jsonObject;
        List<RepresentativeSearchDto> representatives = findByName(searchString).stream().limit(20l).toList();

        for (RepresentativeSearchDto dto : representatives) {
            jsonObject = new JSONObject()
                    .put("id", dto.id())
                    .put("name", dto.name());

            representativeList.put(jsonObject);
        }//for

        return (representativeList);

    }

    @SneakyThrows
    private JSONArray offerSearchResult(String searchString) {
        JSONArray offerList = new JSONArray();
        JSONObject jsonObject;
        List<Offer> offers = findOffersByDescriptionOrderCode(searchString).stream().limit(20l).toList();

        for (Offer o : offers) {
            jsonObject = new JSONObject()
                    .put("id", o.getId())
                    .put("description", o.getDescription())
                    .put("subject", o.getSubject())
                    .put("orderCode", o.getOrderCode());

            offerList.put(jsonObject);
        }//for

        return (offerList);

    }

}
