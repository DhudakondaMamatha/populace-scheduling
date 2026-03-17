package com.populace.repository;

import com.populace.domain.Site;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SiteRepository extends JpaRepository<Site, Long> {
    List<Site> findByBusiness_IdAndDeletedAtIsNull(Long businessId);
    Optional<Site> findByIdAndBusiness_IdAndDeletedAtIsNull(Long id, Long businessId);
}