package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.User;

public record UserListDto(
        Long id,
        String name,
        String displayName,
        String occupation,
        String photoUrl,
        String username,
        String role,
//        List<Permission> permissions,
        Boolean active,
        String signatureFileName
) {
    public UserListDto(User user) {
        this(
                user.getId(),
                user.getName(),
                user.getDisplayName(),
                user.getOccupation(),
                user.getPhotoUrl(),
                user.getUsername(),
                user.getRole(),
//              user.getPermissions(),
                user.getActive(),
                user.getSignatureFile()
        );
    }
}
