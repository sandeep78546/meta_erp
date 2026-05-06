package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Department;

public record DepartmentDto(
        Long id,
        String description,
        boolean active
) {

    public DepartmentDto (Department department) {
        this(
                department.getId(),
                department.getDescription(),
                department.isActive()
        );
    }

}
