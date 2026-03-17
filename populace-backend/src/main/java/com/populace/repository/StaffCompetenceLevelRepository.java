package com.populace.repository;

import com.populace.domain.StaffCompetenceLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Repository
public interface StaffCompetenceLevelRepository extends JpaRepository<StaffCompetenceLevel, Long> {

    List<StaffCompetenceLevel> findByStaff_Id(Long staffId);

    @Modifying
    @Transactional
    @Query("DELETE FROM StaffCompetenceLevel c WHERE c.staff.id = :staffId")
    void deleteAllByStaffId(@Param("staffId") Long staffId);
}