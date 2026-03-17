package com.populace.domain;

import com.populace.domain.enums.ProficiencyLevel;
import com.populace.domain.enums.SkillLevel;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.LocalDate;

@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name = "staff_roles")
public class StaffRole extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private StaffMember staff;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_level", length = 2)
    private SkillLevel skillLevel = SkillLevel.L2;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "proficiency_level")
    private ProficiencyLevel proficiencyLevel = ProficiencyLevel.competent;

    @Column(name = "is_primary")
    private boolean primary = false;

    @Column(name = "certified_at")
    private LocalDate certifiedAt;

    @Column(name = "certification_expires_at")
    private LocalDate certificationExpiresAt;

    @Column(name = "min_break_minutes")
    private Integer minBreakMinutes;

    @Column(name = "max_break_minutes")
    private Integer maxBreakMinutes;

    @Column(name = "max_break_duration_minutes")
    private Integer maxBreakDurationMinutes;

    @Column(name = "min_work_minutes_before_break")
    private Integer minWorkMinutesBeforeBreak;

    @Column(name = "max_continuous_work_minutes")
    private Integer maxContinuousWorkMinutes;

    @Column(name = "is_active")
    private boolean active = true;

    @Column(name = "competence_level", length = 2)
    private String competenceLevel;

    public boolean isCertificationValid() {
        if (certificationExpiresAt == null) return true;
        return !LocalDate.now().isAfter(certificationExpiresAt);
    }

    public boolean hasBreakOverride() {
        return minBreakMinutes != null || maxBreakMinutes != null
                || maxBreakDurationMinutes != null
                || minWorkMinutesBeforeBreak != null
                || maxContinuousWorkMinutes != null;
    }
}
