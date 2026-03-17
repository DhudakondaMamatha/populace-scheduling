package com.populace.domain;

import com.populace.domain.enums.ShiftStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;


@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "shifts")
public class Shift extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "site_id", nullable = false)
    private Site site;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @Column(name = "break_duration_minutes")
    private Integer breakDurationMinutes = 0;

    @Column(name = "total_hours", insertable = false, updatable = false)
    private BigDecimal totalHours;

    @Column(name = "staff_required")
    private Integer staffRequired = 1;

    @Column(name = "staff_allocated")
    private Integer staffAllocated = 0;

    @Column(name = "fill_rate")
    private BigDecimal fillRate = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(nullable = false)
    private ShiftStatus status = ShiftStatus.open;

    @Column(name = "template_shift_id")
    private Long templateShiftId;

    private String notes;

    public int getRemainingSlots() { return Math.max(0, staffRequired - staffAllocated); }
    public boolean isFilled() { return staffAllocated >= staffRequired; }
    public boolean isOpen() { return status == ShiftStatus.open || status == ShiftStatus.partially_filled; }
}
