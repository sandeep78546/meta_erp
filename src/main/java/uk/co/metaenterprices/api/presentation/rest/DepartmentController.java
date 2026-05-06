package uk.co.metaenterprices.api.presentation.rest;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.transaction.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;
import uk.co.metaenterprices.api.application.DepartmentService;
import uk.co.metaenterprices.api.domain.Department;
import uk.co.metaenterprices.api.domain.dto.DepartmentDto;
import uk.co.metaenterprices.api.domain.repository.DepartmentRepository;

import java.util.List;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentRepository departmentRepository;
    private final DepartmentService departmentService;

    public DepartmentController(DepartmentRepository departmentRepository, DepartmentService departmentService) {
        this.departmentRepository = departmentRepository;
        this.departmentService = departmentService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<DepartmentDto> create(@RequestBody DepartmentDto departmentDto, UriComponentsBuilder uriBuilder) {
        Department department = new Department(departmentDto);
        department.setActive(true);
        departmentRepository.save(department);
        var uri = uriBuilder.path("/departments/{id}").buildAndExpand(department.getId()).toUri();
        return ResponseEntity.created(uri).body(new DepartmentDto(department));
    }

    @GetMapping
    public ResponseEntity<List<DepartmentDto>> list() {
        List<DepartmentDto> list = departmentRepository.findAll().stream().filter(Department::isActive).map(DepartmentDto::new).toList();
        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDto> detail(@PathVariable("id") Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        return ResponseEntity.ok(new DepartmentDto(department));
    }

    @PutMapping("/{id}")

    public ResponseEntity<DepartmentDto> update(@PathVariable("id") Long id, @RequestBody    DepartmentDto departmentDto, HttpServletRequest request) throws Exception {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        departmentService.update(department, departmentDto, request);
        return ResponseEntity.ok(new DepartmentDto(department));
    }

    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Department not found"));
        department.setActive(false);
        departmentRepository.save(department);
        return ResponseEntity.noContent().build();
    }


}
