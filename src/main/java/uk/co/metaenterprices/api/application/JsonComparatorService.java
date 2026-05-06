package uk.co.metaenterprices.api.application;

import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
public class JsonComparatorService {

    private static final Logger log = LoggerFactory.getLogger(JsonComparatorService.class);

    private Integer MAX_JSON_SIZE = 500;


    @Value("${jsondiif.endpoint}")
    private String jsonDiffEndpoint;

    private static final Set<String> NODES_TO_IGNORE = new HashSet<>(Arrays.asList(
            "metaCompany.logoFile",
            "metaCompany.footerFile",
            "metaCompany.stampFile",
            "contact.bankAccounts",
            "generatedFiles",
            "metaCompany.footer",
            "contact.addresses",
            "contact.countryId",
            "contact.active",
            //"products",
            "sale.metaCompany.logoFile",
            "sale.metaCompany.footerFile",
            "sale.metaCompany.stampFile",
            "purchase.metaCompany.footerFile",
            "purchase.metaCompany.logoFile",
            "purchase.metaCompany.stampFile",
            "passwordConfirmation"
    ));

    public String compare(String json1, String json2) {
        return this.compare(json1, json2, null);
    }

    public String compare(String json1, String json2, String module) {
        RestTemplate restTemplate = new RestTemplate();
        // Criando o objeto JSON

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        JSONObject jsonCompare1 = new JSONObject(json1);
        JSONObject jsonCompare2 = new JSONObject(json2);

        JSONObject jsonRequest = new JSONObject();
        jsonRequest.put("json1", jsonCompare1);
        jsonRequest.put("json2", jsonCompare2);
        jsonRequest.put("module", module);

        HttpEntity<String> requestEntity = new HttpEntity<>(jsonRequest.toString(), headers);
        try{
            return restTemplate.postForObject(jsonDiffEndpoint, requestEntity, String.class);
        } catch (Exception e) {
            log.error("Jsondiff request error: {}", e.toString());
        }

        return "";
        // response.toString()



/*
        log.info("About to compare old and new contract versions");
        JSONObject obj1 = new JSONObject(json1);
        JSONObject obj2 = new JSONObject(json2);
        JSONArray differences = new JSONArray();
        compareJsonObjects("", obj1, obj2, differences);
        log.info("Comparison finished. Found {} differences.", differences.length());
        if (!differences.isEmpty()) {
            log.info("Differences found: {}", differences.toString());
        }//if
        if (differences.toString().getBytes().length > MAX_JSON_SIZE) {
            String fields = fieldsChanged(differences);
            log.warn("Differences size exceed maximum of {}. Only field names will be provided: {}", MAX_JSON_SIZE, fields);
            return fields;
        } else {
            return differences.toString();
        }//if
        */
    }

    private String fieldsChanged(JSONArray differences) {
        JSONArray keys = new JSONArray();

        for (int i = 0; i < differences.length(); i++) {
            keys.put(differences.getJSONObject(i).getString("field"));
        }//for

        return keys.toString();
    }

    private void compareJsonObjects(String prefix, JSONObject obj1, JSONObject obj2, JSONArray differences) {
        for (String key : obj1.keySet()) {
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            if (isStringPartiallyContained(fullKey, NODES_TO_IGNORE)) {
                continue;
            }

            if (!obj2.has(key)) {
                addDifference(differences, fullKey, obj1.get(key), null);
            } else {
                Object value1 = obj1.get(key);
                Object value2 = obj2.get(key);
                compareValues(fullKey, value1, value2, differences);
            }
        }

        // Check for keys in obj2 that are not in obj1
        for (String key : obj2.keySet()) {
            String fullKey = prefix.isEmpty() ? key : prefix + "." + key;
            if (isStringPartiallyContained(fullKey, NODES_TO_IGNORE)) {
                continue;
            }

            if (!obj1.has(key)) {
                addDifference(differences, fullKey, null, obj2.get(key));
            }
        }
    }

    private void compareValues(String key, Object value1, Object value2, JSONArray differences) {
        if (value1 instanceof JSONObject && value2 instanceof JSONObject) {
            compareJsonObjects(key, (JSONObject) value1, (JSONObject) value2, differences);
        } else if (value1 instanceof JSONArray && value2 instanceof JSONArray) {
            compareJsonArrays(key, (JSONArray) value1, (JSONArray) value2, differences);
        } else {
            if (!Objects.equals(value1, value2)) {
                addDifference(differences, key, value1, value2);
            }
        }
    }

    private void compareJsonArrays(String key, JSONArray array1, JSONArray array2, JSONArray differences) {
        if (isStringPartiallyContained(key, NODES_TO_IGNORE)) {
            return;
        }

        // Convert JSONArray to List<Object> for comparison
        List<Object> list1 = jsonArrayToList(array1);
        List<Object> list2 = jsonArrayToList(array2);

        // Sort lists to ignore order differences
        Collections.sort(list1, Comparator.comparing(Object::toString));
        Collections.sort(list2, Comparator.comparing(Object::toString));

        if (list1.size() != list2.size()) {
            if (list1.size() > list2.size()) {
                removedElements(differences, key, list1, list2);
            } else {
                addedElements(differences, key, list1, list2);
            }//if
            return;
        }

        if (!list1.equals(list2)) {
            log.info("Comparing two JSONArray elements");
            for (int i = 0; i < list1.size(); i++) {
                log.info("Element 1: {}", list1.get(i));
                log.info("Element 2: {}", list2.get(i));

                log.info("About to convert them to JSONObjects");
                JSONObject obj1 = new JSONObject(list1.get(i).toString());
                JSONObject obj2 = new JSONObject(list2.get(i).toString());

                log.info("JSONObject converted from element 1: {}", obj1);
                log.info("JSONObject converted from element 2: {}", obj2);

                log.info("About to compare the JSONObjects");
//                compareJsonObjects(key,obj1,obj2,differences);
                compareValues(key,obj1,obj2,differences);
            }//for
        }//if

    }

    private void removedElements(JSONArray differences, String key, List<Object> list1, List<Object> list2) {
        for (int i = list1.size() - 1; i >= list2.size(); i--) {
            addDifference(differences, key, list1.get(i), "");
        }//for
    }

    private void addedElements(JSONArray differences, String key, List<Object> list1, List<Object> list2) {
        for (int i = list2.size() - 1; i >= list1.size(); i--) {
            addDifference(differences, key, "", list2.get(i));
        }//for
    }

    private List<Object> jsonArrayToList(JSONArray jsonArray) {
        List<Object> list = new ArrayList<>();
        for (int i = 0; i < jsonArray.length(); i++) {
            Object element = jsonArray.get(i);
            if (element instanceof JSONObject || element instanceof JSONArray) {
                list.add(element.toString()); // Use toString() for comparison
            } else {
                list.add(element);
            }
        }
        return list;
    }

    private void addDifference(JSONArray differences, String key, Object oldValue, Object newValue) {
        if ("password".equals(key)) {
            oldValue = "********";
            newValue = "********";
        }

        JSONObject difference = new JSONObject();

        difference.put("field", key);
        difference.put("oldValue", oldValue);
        difference.put("newValue", newValue);

        differences.put(difference);

    }

    public boolean isStringPartiallyContained(String input, Set<String> stringSet) {
//        return stringSet.contains(input);
        for (String s : stringSet) {
            if (input.contains(s)) {
                return true;
            }//if
        }//for
        return false;
    }

}