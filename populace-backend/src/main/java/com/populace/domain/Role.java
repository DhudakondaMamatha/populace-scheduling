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
@Table(name = "roles")
public class Role extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @Column(nullable = false)
    private String name;

    private String code;
    private String description;

    @Column(length = 7)
    private String color;

    @Column(name = "break_required_after_hours", precision = 5, scale = 2)
    private BigDecimal breakRequiredAfterHours;

    @Column(name = "break_duration_minutes")
    private Integer breakDurationMinutes;

    @Column(name = "max_continuous_work_minutes")
    private Integer maxContinuousWorkMinutes;

    @Column(name = "max_breaks_per_shift")
    private Integer maxBreaksPerShift;

    @Column(name = "is_default", nullable = false)
    private boolean defaultRole = false;

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

}
