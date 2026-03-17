package com.populace.service;

import com.populace.common.exception.ResourceNotFoundException;
import com.populace.common.exception.ValidationException;
import com.populace.domain.*;
import com.populace.domain.enums.AllocationReadiness;
import com.populace.domain.enums.EmploymentStatus;
import com.populace.domain.enums.EmploymentType;
import com.populace.domain.enums.SkillLevel;
import com.populace.dto.request.RoleAssignmentRequest;
import com.populace.dto.request.StaffCreateRequest;
import com.populace.dto.request.StaffUpdateRequest;
import com.populace.dto.response.RoleSummaryDto;
import com.populace.dto.response.SiteSummaryDto;
import com.populace.dto.response.StaffResponseDto;
import com.populace.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class StaffService {

    private static final Set<String> VALID_COMPETENCE_LEVELS = Set.of("L1", "L2", "L3");

    private final StaffMemberRepository staffRepository;
    private final StaffRoleRepository staffRoleRepository;
    private final StaffSiteRepository staffSiteRepository;
    private final StaffCompetenceLevelRepository competenceLevelRepository;
    private final StaffCompensationRepository staffCompensationRepository;
    private final RoleRepository roleRepository;
    private final SiteRepository siteRepository;
    private final BusinessRepository businessRepository;
    private final StaffWorkParametersRepository staffWorkParametersRepository;

    @Transactional(readOnly = true)
    public List<StaffResponseDto> listStaff(Long businessId, String status, String employmentType,
                                             Long roleId, Long siteId, String search) {
        return staffRepository.findByBusiness_IdAndDeletedAtIsNull(businessId).stream()
            .filter(staff -> {
                if (status != null && !status.isEmpty())
                    if (!staff.getEmploymentStatus().name().equalsIgnoreCase(status)) return false;
                if (employmentType != null && !employmentType.isEmpty())
                    if (!staff.getEmploymentType().name().equalsIgnoreCase(employmentType)) return false;
                if (roleId != null) {
                    boolean hasRole = staffRoleRepository.findByStaff_IdAndActive(staff.getId(), true)
                        .stream().anyMatch(sr -> sr.getRole().getId().equals(roleId));
                    if (!hasRole) return false;
                }
                if (siteId != null) {
                    boolean hasSite = staffSiteRepository.findByStaff_IdAndActive(staff.getId(), true)
                        .stream().anyMatch(ss -> ss.getSite().getId().equals(siteId));
                    if (!hasSite) return false;
                }
                if (search != null && !search.isEmpty()) {
                    String s = search.toLowerCase();
                    String fullName = (staff.getFirstName() + " " + staff.getLastName()).toLowerCase();
                    boolean matches = fullName.contains(s)
                        || (staff.getEmail() != null && staff.getEmail().toLowerCase().contains(s))
                        || (staff.getEmployeeCode() != null && staff.getEmployeeCode().toLowerCase().contains(s));
                    if (!matches) return false;
                }
                return true;
            })
            .map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public StaffResponseDto getStaffById(Long businessId, Long staffId) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        return toDto(staff);
    }

    @Transactional
    public StaffResponseDto createStaff(Long businessId, StaffCreateRequest request) {
        Business business = businessRepository.findById(businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Business", businessId));

        StaffMember staff = new StaffMember();
        staff.setBusiness(business);
        staff.setFirstName(request.firstName());
        staff.setLastName(request.lastName());
        staff.setEmail(request.email());
        staff.setPhone(request.phone());
        staff.setEmployeeCode(request.employeeCode());
        staff.setEmploymentType(parseEmploymentType(request.employmentType()));
        staff.setEmploymentStatus(EmploymentStatus.active);
        staff = staffRepository.save(staff);

        if (request.roles() != null) {
            boolean isFirst = true;
            for (RoleAssignmentRequest r : request.roles()) {
                createStaffRole(staff, r.roleId(), isFirst, r.skillLevel());
                isFirst = false;
            }
        }
        if (request.siteIds() != null)
            for (Long siteId : request.siteIds()) createStaffSite(staff, siteId);

        StaffWorkParameters wp = new StaffWorkParameters();
        wp.setStaff(staff);
        wp.setEffectiveFrom(LocalDate.now());
        wp.setMinHoursPerDay(request.minHoursPerDay() != null ? java.math.BigDecimal.valueOf(request.minHoursPerDay()) : null);
        wp.setMaxHoursPerDay(request.maxHoursPerDay() != null ? java.math.BigDecimal.valueOf(request.maxHoursPerDay()) : null);
        wp.setMinHoursPerWeek(request.minHoursPerWeek() != null ? java.math.BigDecimal.valueOf(request.minHoursPerWeek()) : null);
        wp.setMaxHoursPerWeek(request.maxHoursPerWeek() != null ? java.math.BigDecimal.valueOf(request.maxHoursPerWeek()) : null);
        wp.setMinHoursPerMonth(request.minHoursPerMonth() != null ? java.math.BigDecimal.valueOf(request.minHoursPerMonth()) : null);
        wp.setMaxHoursPerMonth(request.maxHoursPerMonth() != null ? java.math.BigDecimal.valueOf(request.maxHoursPerMonth()) : null);
        wp.setMonthlyTargetHours(request.maxHoursPerMonth() != null ? java.math.BigDecimal.valueOf(request.maxHoursPerMonth()) : null);
        wp.setMinDaysOffPerWeek(request.minDaysOffPerWeek());
        wp.setMaxSitesPerDay(request.maxSitesPerDay());
        staffWorkParametersRepository.save(wp);

        if (request.roles() != null) {
            for (RoleAssignmentRequest r : request.roles()) {
                Role role = roleRepository.findById(r.roleId()).orElse(null);
                if (role != null) {
                    StaffCompensation comp = new StaffCompensation();
                    comp.setStaff(staff);
                    comp.setRole(role);
                    comp.setCompensationType(com.populace.domain.enums.CompensationType.valueOf(request.compensationType().toLowerCase()));
                    comp.setHourlyRate(request.hourlyRate() != null ? java.math.BigDecimal.valueOf(request.hourlyRate()) : null);
                    comp.setMonthlySalary(request.monthlyRate() != null ? java.math.BigDecimal.valueOf(request.monthlyRate()) : null);
                    comp.setEffectiveFrom(LocalDate.now());
                    staffCompensationRepository.save(comp);
                }
            }
        }
        return toDto(staff);
    }

    @Transactional
    public StaffResponseDto updateStaff(Long businessId, Long staffId, StaffUpdateRequest request) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        if (request.firstName() != null) staff.setFirstName(request.firstName());
        if (request.lastName() != null) staff.setLastName(request.lastName());
        if (request.email() != null) staff.setEmail(request.email());
        if (request.phone() != null) staff.setPhone(request.phone());
        if (request.employeeCode() != null) staff.setEmployeeCode(request.employeeCode());
        if (request.employmentType() != null) staff.setEmploymentType(parseEmploymentType(request.employmentType()));
        if (request.employmentStatus() != null) staff.setEmploymentStatus(parseEmploymentStatus(request.employmentStatus()));
        if (request.mustGoOnLeaveAfterDays() != null) staff.setMustGoOnLeaveAfterDays(request.mustGoOnLeaveAfterDays());
        if (request.accruesOneDayLeaveAfterDays() != null) staff.setAccruesOneDayLeaveAfterDays(request.accruesOneDayLeaveAfterDays());
        return toDto(staffRepository.save(staff));
    }

    @Transactional
    public void terminateStaff(Long businessId, Long staffId) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        staff.setEmploymentStatus(EmploymentStatus.terminated);
        staff.setDeletedAt(Instant.now());
        staffRepository.save(staff);
    }

    @Transactional
    public StaffResponseDto assignRoles(Long businessId, Long staffId, List<Long> roleIds) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        staffRoleRepository.deleteAllByStaff_Id(staffId);
        staffRoleRepository.flush();
        boolean isFirst = true;
        for (Long roleId : roleIds) { createStaffRole(staff, roleId, isFirst, "L2"); isFirst = false; }
        return toDto(staff);
    }

    @Transactional
    public StaffResponseDto assignSites(Long businessId, Long staffId, List<Long> siteIds) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        staffSiteRepository.deleteAllByStaff_Id(staffId);
        for (Long siteId : siteIds) createStaffSite(staff, siteId);
        return toDto(staff);
    }

    @Transactional
    public List<String> updateCompetenceLevels(Long businessId, Long staffId, List<String> levels) {
        StaffMember staff = staffRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(staffId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Staff", staffId));
        for (String level : levels)
            if (!VALID_COMPETENCE_LEVELS.contains(level))
                throw new ValidationException("competenceLevels", "Invalid level: " + level);
        Set<String> unique = Set.copyOf(levels);
        competenceLevelRepository.deleteAllByStaffId(staffId);
        for (String level : unique) competenceLevelRepository.save(new StaffCompetenceLevel(staff, level));
        return unique.stream().sorted().toList();
    }

    private void createStaffRole(StaffMember staff, Long roleId, boolean isPrimary, String skillLevel) {
        Role role = roleRepository.findById(roleId).orElse(null);
        if (role == null) return;
        StaffRole sr = new StaffRole();
        sr.setStaff(staff); sr.setRole(role); sr.setPrimary(isPrimary); sr.setActive(true);
        try { sr.setSkillLevel(skillLevel != null && !skillLevel.isEmpty() ? SkillLevel.valueOf(skillLevel.toUpperCase()) : SkillLevel.L2); }
        catch (Exception e) { sr.setSkillLevel(SkillLevel.L2); }
        staffRoleRepository.save(sr);
    }

    private void createStaffSite(StaffMember staff, Long siteId) {
        Site site = siteRepository.findById(siteId).orElse(null);
        if (site == null) return;
        StaffSite ss = new StaffSite();
        ss.setStaff(staff); ss.setSite(site); ss.setActive(true);
        staffSiteRepository.save(ss);
    }

    private EmploymentType parseEmploymentType(String type) {
        if (type == null) return EmploymentType.permanent;
        try { return EmploymentType.valueOf(type.toLowerCase()); } catch (Exception e) { return EmploymentType.permanent; }
    }

    private EmploymentStatus parseEmploymentStatus(String status) {
        if (status == null) return EmploymentStatus.active;
        try { return EmploymentStatus.valueOf(status.toLowerCase()); } catch (Exception e) { return EmploymentStatus.active; }
    }

    private StaffResponseDto toDto(StaffMember staff) {
        List<StaffRole> staffRoles = staffRoleRepository.findByStaff_IdAndActive(staff.getId(), true);
        List<StaffSite> staffSites = staffSiteRepository.findByStaff_IdAndActive(staff.getId(), true);
        List<String> competenceLevelNames;
        try { competenceLevelNames = competenceLevelRepository.findByStaff_Id(staff.getId()).stream().map(StaffCompetenceLevel::getLevel).sorted().toList(); }
        catch (Exception e) { competenceLevelNames = List.of(); }
        StaffWorkParameters wp = staffWorkParametersRepository.findCurrentByStaffId(staff.getId()).orElse(null);
        List<RoleSummaryDto> roles = staffRoles.stream()
            .map(sr -> RoleSummaryDto.withSkillLevel(sr.getRole().getId(), sr.getRole().getName(), sr.getSkillLevel() != null ? sr.getSkillLevel().name() : "L2"))
            .toList();
        List<SiteSummaryDto> sites = staffSites.stream()
            .map(ss -> new SiteSummaryDto(ss.getSite().getId(), ss.getSite().getName())).toList();
        return new StaffResponseDto(
            staff.getId(), staff.getEmployeeCode(), staff.getFirstName(), staff.getLastName(),
            staff.getEmail(), staff.getPhone(), staff.getSecondaryPhone(),
            staff.getEmploymentStatus().name(), staff.getEmploymentType().name(),
            staff.getHireDate(), staff.getTerminationDate(), roles, sites, competenceLevelNames,
            staff.getVersion(),
            wp != null ? wp.getMinHoursPerDay() : null, wp != null ? wp.getMaxHoursPerDay() : null,
            wp != null ? wp.getMinHoursPerWeek() : null, wp != null ? wp.getMaxHoursPerWeek() : null,
            wp != null ? wp.getMinHoursPerMonth() : null, wp != null ? wp.getMaxHoursPerMonth() : null,
            wp != null ? wp.getMinDaysOffPerWeek() : null, wp != null ? wp.getMaxSitesPerDay() : null,
            wp != null ? wp.getMonthlyTargetHours() : null,
            staff.getMustGoOnLeaveAfterDays(), staff.getAccruesOneDayLeaveAfterDays(),
            staff.getLastWorkedDate(), staff.getConsecutiveWorkDays(),
            staff.getAccruedMandatoryLeaveDays(), computeAllocationReadiness(staff));
    }

    private String computeAllocationReadiness(StaffMember staff) {
        List<StaffRole> activeRoles = staffRoleRepository.findByStaff_IdAndActive(staff.getId(), true);
        if (activeRoles.isEmpty()) return AllocationReadiness.NO_ASSIGNED_ROLE.name();
        List<StaffSite> activeSites = staffSiteRepository.findByStaff_IdAndActive(staff.getId(), true);
        if (activeSites.isEmpty()) return AllocationReadiness.NO_ASSIGNED_SITE.name();
        Optional<StaffWorkParameters> wp = staffWorkParametersRepository.findCurrentByStaffId(staff.getId());
        if (wp.isEmpty()) return AllocationReadiness.MISSING_WORK_PARAMETERS.name();
        boolean hasComp = activeRoles.stream().anyMatch(sr ->
            staffCompensationRepository.findActiveByStaffIdAndRoleIdAndDate(staff.getId(), sr.getRole().getId(), LocalDate.now()).isPresent());
        if (!hasComp) return AllocationReadiness.MISSING_COMPENSATION.name();
        return AllocationReadiness.READY.name();
    }
}
