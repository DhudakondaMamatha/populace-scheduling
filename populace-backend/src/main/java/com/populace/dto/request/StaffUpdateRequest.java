package com.populace.dto.request;

import jakarta.validation.constraints.Email;
import java.math.BigDecimal;

public record StaffUpdateRequest(
    String firstName,
    String lastName,
    @Email String email,
    String phone,
    String employeeCode,
    String employmentType,
    String employmentStatus,
    BigDecimal minHoursPerDay,
    BigDecimal maxHoursPerDay,
    BigDecimal minHoursPerWeek,
    BigDecimal maxHoursPerWeek,
    BigDecimal minHoursPerMonth,
    BigDecimal maxHoursPerMonth,
    Integer minDaysOffPerWeek,
    Integer maxSitesPerDay,
    BigDecimal monthlyTargetHours,
    Integer mustGoOnLeaveAfterDays,
    Integer accruesOneDayLeaveAfterDays
) {}
