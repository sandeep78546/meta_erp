package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Permission;
import uk.co.metaenterprices.api.domain.User;

import java.util.List;

public record UserDetailDto(
        Long id,
        String name,
        String displayName,
        String occupation,
        String photoUrl,
        String signatureFile,
        String username,
        String role,
        List<Permission> permissions,
        Boolean active,
        String signatureFileName,
        Boolean enable2fa) {

    public UserDetailDto(User user) {
        this(
                user.getId(),
                user.getName(),
                user.getDisplayName(),
                user.getOccupation(),
                user.getPhotoUrl(),
                user.getSignatureFile(),
                user.getUsername(),
                user.getRole(),
                user.getPermissions(),
                user.getActive(),
                user.getSignatureFileName(),
                user.getEnable2fa());
    }
}
