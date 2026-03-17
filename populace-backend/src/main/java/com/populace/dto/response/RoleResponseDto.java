package com.populace.dto.response;

public record RoleResponseDto(
    Long id,
    String name,
    String code,
    String description,
    String color,
    boolean defaultRole,
    boolean active
) {}
