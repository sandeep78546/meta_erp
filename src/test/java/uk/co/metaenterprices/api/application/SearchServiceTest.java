package uk.co.metaenterprices.api.application;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import uk.co.metaenterprices.api.domain.dto.ContactSearchDto;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class SearchServiceTest {

    @Autowired
    SearchService searchService;

    @Test
    public void shouldReturnContact() {
        List<ContactSearchDto> contatos = searchService.findByNameCodeVatRegistration("lima");
        assertTrue(contatos.size() > 0);
    }
}
