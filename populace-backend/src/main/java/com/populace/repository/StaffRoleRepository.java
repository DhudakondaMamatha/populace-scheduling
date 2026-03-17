package com.populace.repository;

import com.populace.domain.StaffRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffRoleRepository extends JpaRepository<StaffRole, Long> {
	List<StaffRole> findByStaff_Id(Long staffId);
    List<StaffRole> findByStaff_IdAndActive(Long staffId, boolean active);
    Optional<StaffRole> findByStaff_IdAndRole_Id(Long staffId, Long roleId);
    void deleteAllByStaff_Id(Long staffId);

    @Query("SELECT sr FROM StaffRole sr WHERE sr.staff.id = :staffId AND sr.primary = true AND sr.active = true")
    Optional<StaffRole> findPrimaryRoleByStaffId(@Param("staffId") Long staffId);

    @Query("SELECT sr FROM StaffRole sr WHERE sr.staff.id = :staffId AND sr.role.id = :roleId AND sr.active = true")
    Optional<StaffRole> findByStaffIdAndRoleIdAndIsActiveTrue(@Param("staffId") Long staffId, @Param("roleId") Long roleId);
}