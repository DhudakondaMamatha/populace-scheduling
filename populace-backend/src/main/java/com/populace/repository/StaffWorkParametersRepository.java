package com.populace.repository;

import com.populace.domain.StaffWorkParameters;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StaffWorkParametersRepository extends JpaRepository<StaffWorkParameters, Long> {

    @Query("SELECT swp FROM StaffWorkParameters swp WHERE swp.staff.id = :staffId AND swp.effectiveTo IS NULL ORDER BY swp.effectiveFrom DESC")
    Optional<StaffWorkParameters> findCurrentByStaffId(@Param("staffId") Long staffId);
}