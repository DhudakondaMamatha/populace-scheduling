package com.populace.repository;

import com.populace.domain.StaffCompensation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface StaffCompensationRepository extends JpaRepository<StaffCompensation, Long> {

    @Query("SELECT sc FROM StaffCompensation sc WHERE sc.staff.id = :staffId AND sc.role.id = :roleId AND sc.effectiveFrom <= :date AND (sc.effectiveTo IS NULL OR sc.effectiveTo >= :date)")
    Optional<StaffCompensation> findActiveByStaffIdAndRoleIdAndDate(
        @Param("staffId") Long staffId,
        @Param("roleId") Long roleId,
        @Param("date") LocalDate date);
}