package com.populace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RoleCreateRequest(
    @NotBlank(message = "Name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    String name,
    String code,
    String description,
    @Size(max = 7, message = "Color must be a valid hex code")
    String color,
    Boolean defaultRole
) {}
