package com.populace.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "sites")
public class Site extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false)
    private String name;

    private String code;
    private String address;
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

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "dual_role_enabled")
    private boolean dualRoleEnabled = false;

    @Column(name = "max_concurrent_break_percentage", precision = 3, scale = 2)
    private BigDecimal maxConcurrentBreakPercentage = new BigDecimal("0.25");

    @Column(name = "min_coverage_during_break")
    private Integer minCoverageDuringBreak = 1;

    @Column(name = "enforce_same_role_break_exclusivity")
    private boolean enforceSameRoleBreakExclusivity = true;

}