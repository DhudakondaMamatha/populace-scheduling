package com.populace.domain;

import com.populace.domain.enums.EmploymentStatus;
import com.populace.domain.enums.EmploymentType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "staff_members")
public class StaffMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_id", nullable = false)
    private Business business;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "employee_code")
    private String employeeCode;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name", nullable = false)
    private String lastName;

    private String email;
    private String phone;

    @Column(name = "secondary_phone")
    private String secondaryPhone;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "address_line1")
    private String addressLine1;

    @Column(name = "address_line2")
    private String addressLine2;

    private String city;
    private String state;

    @Column(name = "postal_code")
    private String postalCode;

    private String country;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "employment_type", nullable = false)
    private EmploymentType employmentType = EmploymentType.permanent;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "employment_status", nullable = false)
    private EmploymentStatus employmentStatus = EmploymentStatus.active;

    @Column(name = "hire_date")
    private LocalDate hireDate;

    @Column(name = "termination_date")
    private LocalDate terminationDate;

    private String notes;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    @Column(name = "must_go_on_leave_after_days")
    private Integer mustGoOnLeaveAfterDays;

    @Column(name = "accrues_one_day_leave_after_days")
    private Integer accruesOneDayLeaveAfterDays;

    @Column(name = "last_worked_date")
    private LocalDate lastWorkedDate;

    @Column(name = "consecutive_work_days")
    private Integer consecutiveWorkDays = 0;

    @Column(name = "last_accrual_reset_date")
    private LocalDate lastAccrualResetDate;

    @Column(name = "days_since_last_accrual")
    private Integer daysSinceLastAccrual = 0;

    public int getAccruedMandatoryLeaveDays() {
        if (accruesOneDayLeaveAfterDays == null || accruesOneDayLeaveAfterDays <= 0) return 0;
        if (consecutiveWorkDays == null) return 0;
        return consecutiveWorkDays / accruesOneDayLeaveAfterDays;
    }
    public boolean mustTakeMandatoryLeave() {
        if (mustGoOnLeaveAfterDays == null || mustGoOnLeaveAfterDays <= 0) return false;
        return consecutiveWorkDays != null && consecutiveWorkDays >= mustGoOnLeaveAfterDays;
    }
}
