package com.populace.repository;

import com.populace.domain.StaffMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StaffMemberRepository extends JpaRepository<StaffMember, Long> {
    List<StaffMember> findByBusiness_IdAndDeletedAtIsNull(Long businessId);
    Optional<StaffMember> findByIdAndBusiness_IdAndDeletedAtIsNull(Long id, Long businessId);
}