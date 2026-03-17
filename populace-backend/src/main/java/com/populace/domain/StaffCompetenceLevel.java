package com.populace.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "staff_competence_levels")
public class StaffCompetenceLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "staff_id", nullable = false)
    private StaffMember staff;

    @Column(name = "level", nullable = false, length = 10)
    private String level;

    @Column(name = "achieved_at", nullable = false)
    private LocalDate achievedAt;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    public StaffCompetenceLevel() {
        this.createdAt = Instant.now();
        this.achievedAt = LocalDate.now();
    }

    public StaffCompetenceLevel(StaffMember staff, String level) {
        this();
        this.staff = staff;
        this.level = level;
    }

}
