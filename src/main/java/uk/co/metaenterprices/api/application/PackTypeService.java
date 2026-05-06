package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.PackType;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.PackTypeDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.PackTypeRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class PackTypeService {
    
    private PackTypeRepository packTypeRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;
    
    static final Logger log = LoggerFactory.getLogger(PackTypeService.class);

    
    public PackTypeService (PackTypeRepository packTypeRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.packTypeRepository = packTypeRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }
    
    
    public PackType getById(Long id) throws Exception {
        log.info("Looking for PackType with ID {}", id);

        return packTypeRepository.findByIdAndActiveTrue(id).orElseThrow(() -> new NoSuchElementException("PackType not found"));
    }

    
    public List<PackType> findAll() throws Exception {
        log.info("Find all PackTypes");
        
        return packTypeRepository.findAllByActiveTrue();
    }

    public PackType create(PackType packType) throws Exception {
        packType.setActive(true);
        return packTypeRepository.save(packType);
    }

    public PackType update(Long id, PackTypeDto packTypeDetails, HttpServletRequest request) throws Exception {
        PackType packType = packTypeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("PackType not found for this id :: " + id));

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        PackTypeDto oldPackTypeDto = new PackTypeDto(packType);
        String oldJson = mapper.writeValueAsString(oldPackTypeDto);
        String newJson = mapper.writeValueAsString(packTypeDetails);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, packType.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        packType.setDescription(packTypeDetails.description());
        packType.setActive(packTypeDetails.active());

        return packTypeRepository.save(packType);
    }

    public void delete (Long id) throws Exception {
        log.info("Looking for PackType with ID {} for deletion", id);
        PackType packType = packTypeRepository.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new NoSuchElementException("PackType not found"));
        packTypeRepository.delete(packType);
    }

    
}        
