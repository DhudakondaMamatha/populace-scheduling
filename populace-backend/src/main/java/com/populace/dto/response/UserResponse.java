package com.populace.dto.response;

import com.populace.domain.User;
import com.populace.domain.enums.PermissionLevel;

public record UserResponse(
    Long id,
    String email,
    String firstName,
    String lastName,
    String userType,
    PermissionLevel permissionLevel,
    Long businessId,
    String businessName
) {
    public static UserResponse from(User user) {
        return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getUserType().name(),
            user.getPermissionLevel(),
            user.getBusinessId(),
            user.getBusiness() != null ? user.getBusiness().getName() : null
        );
    }
}
