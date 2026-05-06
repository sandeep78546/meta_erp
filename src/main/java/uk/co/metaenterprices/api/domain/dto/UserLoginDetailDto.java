package uk.co.metaenterprices.api.domain.dto;

import uk.co.metaenterprices.api.domain.Permission;
import uk.co.metaenterprices.api.domain.User;

import java.util.Arrays;
import java.util.List;

public record UserLoginDetailDto(
        Long uuid,
        String role,
        String from,
        String name,
        String displayName,
        String photoURL,
        String signatureFile,
        String email,
        List<Permission> permissions,
        UserLoginSettingsData settings,
        UserLoginShortcutsData shortcuts,
        Boolean enable2fa
) {

    public UserLoginDetailDto(User user) {
        this(
                user.getId(),
                user.getRole().toLowerCase(),
                "custom_db",
                user.getName(),
                user.getDisplayName(),
                user.getPhotoUrl(),
                user.getSignatureFile(),
                user.getUsername(),
                user.getPermissions(),
                new UserLoginSettingsData("", ""),
                new UserLoginShortcutsData(Arrays.asList("apps.calendar", "apps.mailbox", "apps.contacts")),
                user.getEnable2fa()
        );

    }
}
