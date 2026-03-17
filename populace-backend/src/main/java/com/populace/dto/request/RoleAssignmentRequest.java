package com.populace.dto.request;

public record RoleAssignmentRequest(
    Long roleId,
    String skillLevel
) {}
