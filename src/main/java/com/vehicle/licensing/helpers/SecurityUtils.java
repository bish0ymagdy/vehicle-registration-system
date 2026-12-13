package com.vehicle.licensing.helpers;

import com.vehicle.licensing.model.User;
import org.springframework.security.access.AccessDeniedException;

import java.util.Objects;

public final class SecurityUtils {

    public static final String ADMIN_ROLE = "ROLE_ADMIN";

    private SecurityUtils() {
    }

    public static boolean isAdmin(User user) {
        return user.getRoles().stream().anyMatch(role -> ADMIN_ROLE.equals(role.getName()));
    }

    public static void assertOwnerOrAdmin(User currentUser, Long ownerId) {
        if (!isAdmin(currentUser) && !Objects.equals(currentUser.getId(), ownerId)) {
            throw new AccessDeniedException("You can only access your own records");
        }
    }
}