package uk.co.metaenterprices.api.domain.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import uk.co.metaenterprices.api.domain.Permission;

import java.util.List;

public record UserCreateDto(
        @NotBlank
        String name,
        @NotBlank
        String displayName,
        String occupation,
        @NotBlank
        String username,
        @NotBlank
        String password,
        @NotBlank
        String passwordConfirmation,
        @NotNull
        Boolean active,
        String role,
        List<Permission> permissions,
        String signatureFileName
) {

}
