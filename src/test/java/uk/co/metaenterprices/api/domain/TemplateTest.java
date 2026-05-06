package uk.co.metaenterprices.api.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class TemplateTest {

    private Template template;
    private String contentDecode = "Test content for {simple} template with a [{sub-template}]";
    private String contentEncoded = "VGVzdCBjb250ZW50IGZvciB7c2ltcGxlfSB0ZW1wbGF0ZSB3aXRoIGEgW3tzdWItdGVtcGxhdGV9XQ==";
    private List<String> templateKeys = new ArrayList<>();
    
    private static final Logger log = LoggerFactory.getLogger(TemplateTest.class);
    
    
    @BeforeEach
    public void setUp() {
        template = new Template();
        template.setContent(contentEncoded);
        template.setNotRequiredKeys("{{simple}}");
        
        templateKeys.add("{simple}");
        templateKeys.add("[{sub-template}]");
    }
    
    
    @Test
    @DisplayName(value = "Should get the content decoded")
    public void shouldGetDecodedContent() {
        
        log.info(template.getDecodedContent());
        log.info(contentDecode);
        
        assertTrue(template.getDecodedContent().equals(contentDecode));
        
    }
    
    
    @Test
    @DisplayName(value = "Should get template keys")
    public void shouldGetTemplateKeys() {
        
        log.info(template.getKeys().toString());
        log.info(templateKeys.toString());
        
        assertTrue(template.getKeys().containsAll(templateKeys));
        
    }
    
    
    @Test
    @DisplayName(value = "Should confirm that this key IS NOT required")
    public void shouldSayThisKeyIsNotRequired() {
        String key = "{simple}";
        
        log.info("Key: " + key);
        log.info(template.getNotRequiredKeys());
        
        assertFalse(template.isKeyRequired(key));
        
    }
    
    
    @Test
    @DisplayName(value = "Should confirm that this key IS required")
    public void shouldSayThisKeyIsRequired() {
        String key = "{sub-template}";
        
        log.info("Key: " + key);
        log.info(template.getNotRequiredKeys());
        
        assertTrue(template.isKeyRequired(key));
        
    }
}
