package com.populace.service;

import com.populace.common.exception.ResourceNotFoundException;
import com.populace.common.exception.ValidationException;
import com.populace.domain.*;
import com.populace.domain.enums.ShiftStatus;
import com.populace.dto.request.ShiftCreateRequest;
import com.populace.dto.response.ShiftResponseDto;
import com.populace.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RequiredArgsConstructor
@Service
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final BusinessRepository businessRepository;
    private final SiteRepository siteRepository;
    private final RoleRepository roleRepository;

    @Transactional(readOnly = true)
    public List<ShiftResponseDto> listShifts(Long businessId, LocalDate startDate, LocalDate endDate) {
        LocalDate start = startDate != null ? startDate : LocalDate.now();
        LocalDate end = endDate != null ? endDate : start.plusDays(7);
        return shiftRepository.findByBusiness_IdAndShiftDateBetween(businessId, start, end)
            .stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ShiftResponseDto getShiftById(Long businessId, Long shiftId) {
        Shift shift = shiftRepository.findByIdAndBusiness_Id(shiftId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Shift", shiftId));
        return toDto(shift);
    }

    @Transactional
    public ShiftResponseDto createShift(Long businessId, ShiftCreateRequest request) {
        Business business = businessRepository.findById(businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Business", businessId));
        Site site = siteRepository.findById(request.siteId())
            .orElseThrow(() -> new ResourceNotFoundException("Site", request.siteId()));
        Role role = roleRepository.findById(request.roleId())
            .orElseThrow(() -> new ResourceNotFoundException("Role", request.roleId()));

        validateShiftDuration(request.startTime(), request.endTime());

        Shift shift = new Shift();
        shift.setBusiness(business);
        shift.setSite(site);
        shift.setRole(role);
        shift.setShiftDate(request.shiftDate());
        shift.setStartTime(request.startTime());
        shift.setEndTime(request.endTime());
        shift.setBreakDurationMinutes(request.breakDurationMinutes() != null ? request.breakDurationMinutes() : 0);
        shift.setStaffRequired(request.staffRequired() != null ? request.staffRequired() : 1);
        shift.setStaffAllocated(0);
        shift.setStatus(ShiftStatus.open);
        shift.setNotes(request.notes());
        return toDto(shiftRepository.save(shift));
    }

    @Transactional
    public ShiftResponseDto updateShift(Long businessId, Long shiftId, ShiftCreateRequest request) {
        Shift shift = shiftRepository.findByIdAndBusiness_Id(shiftId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Shift", shiftId));

        if (request.siteId() != null)
            shift.setSite(siteRepository.findById(request.siteId())
                .orElseThrow(() -> new ResourceNotFoundException("Site", request.siteId())));
        if (request.roleId() != null)
            shift.setRole(roleRepository.findById(request.roleId())
                .orElseThrow(() -> new ResourceNotFoundException("Role", request.roleId())));
        if (request.shiftDate() != null) shift.setShiftDate(request.shiftDate());
        if (request.startTime() != null) shift.setStartTime(request.startTime());
        if (request.endTime() != null) shift.setEndTime(request.endTime());
        if (request.breakDurationMinutes() != null) shift.setBreakDurationMinutes(request.breakDurationMinutes());
        if (request.staffRequired() != null) shift.setStaffRequired(request.staffRequired());
        if (request.notes() != null) shift.setNotes(request.notes());
        return toDto(shiftRepository.save(shift));
    }

    @Transactional
    public void cancelShift(Long businessId, Long shiftId) {
        Shift shift = shiftRepository.findByIdAndBusiness_Id(shiftId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Shift", shiftId));
        shift.setStaffAllocated(0);
        shift.setStatus(ShiftStatus.cancelled);
        shiftRepository.save(shift);
    }

    private void validateShiftDuration(LocalTime startTime, LocalTime endTime) {
        if (startTime.equals(endTime))
            throw new ValidationException("shift", "Start time and end time cannot be the same.");
    }

    private ShiftResponseDto toDto(Shift shift) {
        return new ShiftResponseDto(
            shift.getId(), shift.getSite().getId(), shift.getSite().getName(),
            shift.getRole().getId(), shift.getRole().getName(), shift.getShiftDate(),
            shift.getStartTime(), shift.getEndTime(), shift.getBreakDurationMinutes(),
            shift.getTotalHours(), shift.getStaffRequired(), shift.getStaffAllocated(),
            shift.getStatus().name(), shift.getNotes());
    }
}
