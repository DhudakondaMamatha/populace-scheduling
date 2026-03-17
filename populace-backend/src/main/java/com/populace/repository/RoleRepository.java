package com.populace.repository;

import com.populace.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    List<Role> findByBusiness_IdAndDeletedAtIsNull(Long businessId);
    Optional<Role> findByIdAndBusiness_IdAndDeletedAtIsNull(Long id, Long businessId);
}