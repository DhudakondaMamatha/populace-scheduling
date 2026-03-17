package com.populace.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "work_parameters")
public class WorkParameters extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false, length = 100)
    private String name;

    private String description;

    @Column(name = "min_hours_per_day")
    private BigDecimal minHoursPerDay;

    @Column(name = "max_hours_per_day")
    private BigDecimal maxHoursPerDay;

    @Column(name = "min_hours_per_week")
    private BigDecimal minHoursPerWeek;

    @Column(name = "max_hours_per_week")
    private BigDecimal maxHoursPerWeek;

    @Column(name = "min_days_off_per_week")
    private Integer minDaysOffPerWeek;

    @Column(name = "min_hours_per_month")
    private BigDecimal minHoursPerMonth;

    @Column(name = "max_hours_per_month")
    private BigDecimal maxHoursPerMonth;

    @Column(name = "break_after_hours")
    private BigDecimal breakAfterHours;

    @Column(name = "min_break_duration_minutes")
    private Integer minBreakDurationMinutes;

    @Column(name = "min_rest_between_shifts_hours")
    private BigDecimal minRestBetweenShiftsHours;

    @Column(name = "daily_overtime_threshold")
    private BigDecimal dailyOvertimeThreshold;

    @Column(name = "weekly_overtime_threshold")
    private BigDecimal weeklyOvertimeThreshold;

    @Column(name = "is_default")
    private boolean isDefault;

    @Column(name = "is_active")
    private boolean active = true;

}