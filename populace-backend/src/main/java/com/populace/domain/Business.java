package com.populace.domain;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.populace.domain.enums.SubscriptionStatus;
import com.populace.domain.enums.SubscriptionTier;

import java.math.BigDecimal;
import java.time.Instant;


@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "businesses")
public class Business extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;
    private String address;
    private String industry;
    private String city;
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;

    @Column(name = "contact_name")
    private String contactName;

    @Column(name = "contact_email")
    private String contactEmail;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "subscription_tier", nullable = false)
    private SubscriptionTier subscriptionTier = SubscriptionTier.starter;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "subscription_status", nullable = false)
    private SubscriptionStatus subscriptionStatus = SubscriptionStatus.trial;

    @Column(name = "trial_ends_at")
    private Instant trialEndsAt;

    @Column(name = "billing_email")
    private String billingEmail;

    @Column(nullable = false)
    private String timezone = "UTC";

    @Column(name = "business_code", unique = true, length = 10)
    private String businessCode;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "coverage_window_minutes")
    private Integer coverageWindowMinutes = 30;

    @Column(name = "tolerance_over_percentage", precision = 4, scale = 2)
    private BigDecimal toleranceOverPercentage = new BigDecimal("3.00");

    @Column(name = "tolerance_under_percentage", precision = 4, scale = 2)
    private BigDecimal toleranceUnderPercentage = new BigDecimal("10.00");

    @Column(name = "max_daily_hours_cap", precision = 4, scale = 2, nullable = false)
    private BigDecimal maxDailyHoursCap = new BigDecimal("12.00");

    @Column(name = "max_weekly_hours_cap", precision = 5, scale = 2, nullable = false)
    private BigDecimal maxWeeklyHoursCap = new BigDecimal("48.00");

    @Column(name = "min_rest_between_shifts_hours", nullable = false)
    private Integer minRestBetweenShiftsHours = 11;

    @Column(name = "max_consecutive_days", nullable = false)
    private Integer maxConsecutiveDays = 6;

    @Column(name = "min_break_duration_minutes", nullable = false)
    private Integer minBreakDurationMinutes = 30;

    @Column(name = "max_continuous_work_minutes", nullable = false)
    private Integer maxContinuousWorkMinutes = 300;

    @Column(name = "min_work_before_break_minutes", nullable = false)
    private Integer minWorkBeforeBreakMinutes = 180;

    @Column(name = "min_days_at_site_before_move", nullable = false)
    private Integer minDaysAtSiteBeforeMove = 1;

    @Column(name = "default_max_breaks_per_shift", nullable = false)
    private Integer defaultMaxBreaksPerShift = 2;
}
