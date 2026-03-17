package com.populace.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record StaffResponseDto(
    Long id,
    String employeeCode,
    String firstName,
    String lastName,
    String email,
    String phone,
    String secondaryPhone,
    String employmentStatus,
    String employmentType,
    LocalDate hireDate,
    LocalDate terminationDate,
    List<RoleSummaryDto> roles,
    List<SiteSummaryDto> sites,
    List<String> competenceLevels,
    Long version,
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
    Integer accruesOneDayLeaveAfterDays,
    LocalDate lastWorkedDate,
    Integer consecutiveWorkDays,
    Integer accruedMandatoryLeaveDays,
    String allocationReadiness
) {}
