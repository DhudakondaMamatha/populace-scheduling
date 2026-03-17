package com.populace.repository;

import com.populace.domain.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long>, JpaSpecificationExecutor<Shift> {

    Optional<Shift> findByIdAndBusiness_Id(Long id, Long businessId);

    List<Shift> findByBusiness_IdAndShiftDateBetween(Long businessId, LocalDate startDate, LocalDate endDate);

    @Query("SELECT s FROM Shift s WHERE s.business.id = :businessId AND s.shiftDate BETWEEN :startDate AND :endDate AND s.staffAllocated < s.staffRequired AND s.status != 'cancelled'")
    List<Shift> findUnfilledShifts(@Param("businessId") Long businessId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
}