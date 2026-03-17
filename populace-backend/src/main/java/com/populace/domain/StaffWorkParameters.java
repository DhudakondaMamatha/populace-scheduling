package com.populace.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "staff_work_parameters")
public class StaffWorkParameters extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private StaffMember staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_parameter_id")
    private WorkParameters workParameter;

    @Column(name = "min_hours_per_day", nullable = false)
    private BigDecimal minHoursPerDay;

    @Column(name = "max_hours_per_day", nullable = false)
    private BigDecimal maxHoursPerDay;

    @Column(name = "min_hours_per_week", nullable = false)
    private BigDecimal minHoursPerWeek;

    @Column(name = "max_hours_per_week", nullable = false)
    private BigDecimal maxHoursPerWeek;

    @Column(name = "min_days_off_per_week", nullable = false)
    private Integer minDaysOffPerWeek;

    @Column(name = "min_hours_per_month", nullable = false)
    private BigDecimal minHoursPerMonth;

    @Column(name = "max_hours_per_month", nullable = false)
    private BigDecimal maxHoursPerMonth;

    @Column(name = "monthly_target_hours", precision = 6, scale = 2, nullable = false)
    private BigDecimal monthlyTargetHours;

    @Column(name = "max_sites_per_day", nullable = false)
    private Integer maxSitesPerDay;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    public boolean isCurrentlyActive() {
        LocalDate today = LocalDate.now();
        boolean afterStart = !today.isBefore(effectiveFrom);
        boolean beforeEnd = effectiveTo == null || !today.isAfter(effectiveTo);
        return afterStart && beforeEnd;
    }
}
