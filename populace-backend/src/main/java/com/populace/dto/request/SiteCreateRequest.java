package com.populace.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SiteCreateRequest(
    @NotBlank(message = "Site name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    String name,
    @Size(max = 50) String code,
    String address,
    @Size(max = 100) String city,
    @Size(max = 100) String state,
    @Size(max = 20) String postalCode,
    @Size(max = 100) String country,
    @Size(max = 100) String contactName,
    @Email @Size(max = 255) String contactEmail,
    @Size(max = 50) String contactPhone
) {}
