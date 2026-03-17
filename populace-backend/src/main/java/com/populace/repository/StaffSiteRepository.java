package com.populace.repository;

import com.populace.domain.StaffSite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffSiteRepository extends JpaRepository<StaffSite, Long> {
    List<StaffSite> findByStaff_IdAndActive(Long staffId, boolean active);
    Optional<StaffSite> findByStaff_IdAndSite_Id(Long staffId, Long siteId);
    @Modifying
    @Transactional
    @Query("DELETE FROM StaffSite ss WHERE ss.staff.id = :staffId")
    void deleteAllByStaff_Id(@Param("staffId") Long staffId);
	
}