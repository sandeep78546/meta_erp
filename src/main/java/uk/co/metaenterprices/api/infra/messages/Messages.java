package uk.co.metaenterprices.api.infra.messages;

import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Messages {
    
    private static ResourceBundle messages = ResourceBundle.getBundle("messages");
    private static String translatedMessage;
    
    public static String get(String key) {
        translatedMessage = messages.getString(key);
        return (translatedMessage == null ? key : translatedMessage) ;
    }  
    
    
   public static String formatUnsolvedKeys(String unsolvedKeys) {
        String regex = "\\{[^\\}]+\\}";

        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(unsolvedKeys);

        StringBuilder result = new StringBuilder();
        while (matcher.find()) {
            String match = matcher.group();
            
            matcher.appendReplacement(result, get(match));
            result.append("\r\n");
        }
        matcher.appendTail(result);

        return result.toString();
    }    
    
}


