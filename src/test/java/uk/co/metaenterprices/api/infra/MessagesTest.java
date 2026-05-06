package uk.co.metaenterprices.api.infra;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uk.co.metaenterprices.api.infra.messages.Messages;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class MessagesTest {
    
    private static final Logger log = LoggerFactory.getLogger(MessagesTest.class);
    
    @BeforeEach
    public void setUp() {
        
    }
    
    
    @Test
    @DisplayName(value = "Should get the correct message")
    public void shouldGetCorrectMessage() {
        
        String key = "{company_url_logo}";
        String correctMessage = "Company logo";
        
        log.info("Key: " + key);
        log.info("Correct Message: " + correctMessage);
        
        assertTrue(Messages.get(key).equals(correctMessage));
        
    }
    
    
}
