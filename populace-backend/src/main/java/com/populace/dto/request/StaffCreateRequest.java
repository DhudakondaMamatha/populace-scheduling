package com.populace.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record StaffCreateRequest(
    @NotBlank String firstName,
    @NotBlank String lastName,
    @NotBlank String email,
    @NotBlank String phone,
    @NotBlank String employeeCode,
    @NotBlank String employmentType,
    @NotNull List<RoleAssignmentRequest> roles,
    @NotNull List<Long> siteIds,
    @NotNull Integer minHoursPerDay,
    @NotNull Integer maxHoursPerDay,
    @NotNull Integer minHoursPerWeek,
    @NotNull Integer maxHoursPerWeek,
    @NotNull Integer minHoursPerMonth,
    @NotNull Integer maxHoursPerMonth,
    @NotNull Integer minDaysOffPerWeek,
    @NotNull Integer maxSitesPerDay,
    @NotBlank String compensationType,
    Double hourlyRate,
    Double monthlyRate
) {}
