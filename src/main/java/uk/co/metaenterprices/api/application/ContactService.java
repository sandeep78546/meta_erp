package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Company;
import uk.co.metaenterprices.api.domain.Contact;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.ContactCreateDto;
import uk.co.metaenterprices.api.domain.dto.ContactUpdateDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.ContactRepository;
import uk.co.metaenterprices.api.domain.repository.CountryRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.text.DecimalFormat;
import java.util.NoSuchElementException;

@Service
public class ContactService {

    private final CountryRepository countryRepository;

    private final EntityManager em;

    private final UserService userService;

    private final LogService logService;

    private final JsonComparatorService jsonComparatorService;

    static final Logger log = LoggerFactory.getLogger("ContactService");

    private final ContactRepository contactRepository;


    public ContactService(CountryRepository countryRepository, EntityManager em, UserService userService, LogService logService, JsonComparatorService jsonComparatorService, ContactRepository contactRepository) {
        this.countryRepository = countryRepository;
        this.em = em;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
        this.contactRepository = contactRepository;
    }

    @Transactional
    public Contact create(ContactCreateDto contactCreateDto, HttpServletRequest request) {
        try {
            // Create a new Contact entity from the DTO
            Contact contact = new Contact(contactCreateDto);

            // Retrieve the user from the request token
            User user = userService.findUserByToken(request);

            // Persist the new contact entity
            em.persist(contact);

            // Set the meta code for the contact
            contact.setCodeMeta(createMetaCode(contact));

            // Log the creation action
            logService.register(ModuleEnum.CONTACT, contact.getId(), user.getId(), LogActionEnum.CREATED);

            return contact;
        } catch (
                NoSuchElementException e) {
            log.error("Error creating contact: User not found", e);
            throw new RuntimeException("User not found", e);
        } catch (Exception e) {
            log.error("Error creating contact", e);
            throw new RuntimeException("An error occurred while creating the contact", e);
        }
    }

    @Transactional
    public void update(Contact contact, ContactUpdateDto contactUpdateDto, HttpServletRequest request) throws JsonProcessingException {

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        ContactUpdateDto oldContactUpdateDto = new ContactUpdateDto(contact);
        String oldJson = mapper.writeValueAsString(oldContactUpdateDto);
        String newJson = mapper.writeValueAsString(contactUpdateDto);

        logService.register(ModuleEnum.CONTACT, contact.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson, ModuleEnum.CONTACT.toString()).toString());

        contact.setCodeMeta(createMetaCode(contact));
        contact.updateInfo(contactUpdateDto);
        em.merge(contact);
    }

    @Transactional
    public Contact delete(Long id, HttpServletRequest request) {
        try {
            // Retrieve the company entity
            Contact contact = contactRepository.findById(id).orElseThrow(() -> new NoSuchElementException("Contact not found with ID: " + id));

            User user = userService.findUserByToken(request);

            // Log the changes
            logService.register(ModuleEnum.CONTACT, contact.getId(), user.getId(), LogActionEnum.DELETED);

            // Set the company as inactive
            contact.setActive(false);

            // Merge the updated company entity
            em.merge(contact);

            return contact;
        } catch (NoSuchElementException e) {
            log.error("Error deleting contact: Contact not found", e);
            throw new RuntimeException("Contact not found", e);
        } catch (Exception e) {
            log.error("Error deleting contact", e);
            throw new RuntimeException("An error occurred while deleting the contact", e);
        }
    }

    public String createMetaCode(Contact contact) {
        DecimalFormat df = new DecimalFormat("00000");
        var country = countryRepository.getReferenceById(contact.getCountryId());
        return country.getAlpha2().concat(df.format(contact.getId()));
    }
}
