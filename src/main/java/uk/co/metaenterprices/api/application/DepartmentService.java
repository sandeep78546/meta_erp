package uk.co.metaenterprices.api.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import uk.co.metaenterprices.api.domain.Department;
import uk.co.metaenterprices.api.domain.User;
import uk.co.metaenterprices.api.domain.dto.DepartmentDto;
import uk.co.metaenterprices.api.domain.enumarated.ModuleEnum;
import uk.co.metaenterprices.api.domain.repository.DepartmentRepository;
import uk.co.metaenterprices.api.infra.log.LogActionEnum;
import uk.co.metaenterprices.api.infra.log.LogService;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final UserService userService;
    private final LogService logService;
    private final JsonComparatorService jsonComparatorService;

    public DepartmentService(DepartmentRepository departmentRepository, UserService userService, LogService logService, JsonComparatorService jsonComparatorService) {
        this.departmentRepository = departmentRepository;
        this.userService = userService;
        this.logService = logService;
        this.jsonComparatorService = jsonComparatorService;
    }

    @Transactional
    public void update(Department department, DepartmentDto departmentUpdateDto, HttpServletRequest request) throws Exception {

        User user = userService.findUserByToken(request);

        ObjectMapper mapper = new ObjectMapper();
        DepartmentDto oldDepartmentUpdateDto = new DepartmentDto(department);
        String oldJson = mapper.writeValueAsString(oldDepartmentUpdateDto);
        String newJson = mapper.writeValueAsString(departmentUpdateDto);

        logService.register(ModuleEnum.SYSTEM_SETTINGS, department.getId(), user.getId(), LogActionEnum.UPDATED,
                jsonComparatorService.compare(oldJson, newJson).toString());

        department.updateInfo(departmentUpdateDto);
        departmentRepository.save(department);
    }

}
