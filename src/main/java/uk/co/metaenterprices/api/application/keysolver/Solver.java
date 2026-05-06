package uk.co.metaenterprices.api.application.keysolver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.metaenterprices.api.domain.Contract;
import uk.co.metaenterprices.api.domain.Template;
import uk.co.metaenterprices.api.domain.enumarated.TemplateTypeEnum;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

 public interface Solver {
     
    static final Logger log = LoggerFactory.getLogger("Solver");
  
    
    Map<String, String> solve(List<String> templateKeys, Map<String, String> templateReplacements, Long generatedFileId, Object... objects) throws Exception;
    
    
    default String unsolvedRequiredKeys(Template template, List<String> templateKeys, Map<String, String> templateReplacements) {
        String value = "";
        String unsolvedKeys = "";

        for (String key : templateKeys) {
            if (template.isKeyRequired(key)) {
                value = templateReplacements.get(key);
                if (value == null || value.isEmpty() || value.isBlank()) {
                    unsolvedKeys += key + " ";
                }//if
            }//if
        }//for
        
        return unsolvedKeys;
    }
    
    
    default Map<String, String> populateTemplateReplacements(List<String> templateKeys,  Map<String, String> templateReplacements, Map<String, String> allReplacements) {
        if (templateReplacements == null) {
            templateReplacements = new HashMap<>();
        }//if
        
        log.info("Template keys received to be populated {}", templateKeys.stream().toList().toString());

        for (String key : templateKeys) {
            if (allReplacements.containsKey(key)) {
                templateReplacements.put(key, allReplacements.get(key));
            }//if
        }//for

        log.info("Template keys populated {}", templateReplacements.keySet().stream().toList().toString());
        
        return templateReplacements;
    }

    
    default String finalReplacements(String html, Map<String, String> templateReplacements) {
        for (Map.Entry<String, String> entry : templateReplacements.entrySet()) {

            if (entry.getValue() == null) {
                entry.setValue("");
            }//if

            html = html.replaceAll(Pattern.quote(entry.getKey()), removeSpecialCharacters(entry.getValue()));
        }//for

        return html;
    }
    
    
    default String evaluate(Object o) {
        return (o == null ? "" : o.toString());
    }


    default Long findLanguageId(Contract contract, TemplateTypeEnum type) throws Exception {
        log.info("Looking for language id for contract {} and template type {}", contract.getOrderCode(), type.name());

        try {
             if (type.equals(TemplateTypeEnum.PURCHASE_ORDER)) {
                 log.info("Looking into Purchase data to get the info");
                 if (contract.getPurchase().getContact() != null) {
                     log.info("Found contact {} with languageId {}", contract.getPurchase().getContact().getName(), contract.getPurchase().getContact().getLanguage().getId());
                     return contract.getPurchase().getContact().getLanguage().getId();
                 } else {
                     log.info("Contact is null for purchase {}", contract.getPurchase().getId());
                     return null;
                 }//if
             } else {
                 log.info("Looking into Sale data to get the info");
                 if (contract.getSale().getContact() != null) {
                     log.info("Found contact {} with languageId {}", contract.getSale().getContact().getName(), contract.getSale().getContact().getLanguage().getId());
                     return contract.getSale().getContact().getLanguage().getId();
                 } else {
                     log.info("Contact is null for sale {}", contract.getSale().getId());
                     return null;
                 }//if
             }//if
         } catch (Exception e) {
             String s = String.format("Language not found for template type %s and contract %s ", type.name(), contract.getOrderCode());
             log.error(s);
             throw new IllegalArgumentException(s);
         }//if
     }

     default String removeSpecialCharacters(String s) {
        return s.replaceAll("\\$","&#36;");
     }

}