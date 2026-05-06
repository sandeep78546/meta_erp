package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Permission;
import uk.co.metaenterprices.api.domain.User;

import java.util.List;

public record UserUpdateDto(
        Long id,
        String name,
        String displayName,
        String username,
        String occupation,
        String password,
        String passwordConfirmation,
        Boolean active,
        String role,
        Boolean enable2fa,
        List<Permission> permissions,
        String signatureFileName
) {
    public UserUpdateDto(User user) {
        this(
                user.getId(),
                user.getName(),
                user.getDisplayName(),
                user.getUsername(),
                user.getOccupation(),
                null,
                null,
                user.getActive(),
                user.getRole(),
                user.getEnable2fa(),
                user.getPermissions(),
                user.getSignatureFileName()
        );
    }
}
