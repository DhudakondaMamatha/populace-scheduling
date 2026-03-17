package com.populace.service;

import com.populace.common.exception.ResourceNotFoundException;
import com.populace.domain.Business;
import com.populace.domain.Role;
import com.populace.dto.request.RoleCreateRequest;
import com.populace.dto.response.RoleResponseDto;
import com.populace.repository.BusinessRepository;
import com.populace.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class RoleService {

    private final RoleRepository roleRepository;
    private final BusinessRepository businessRepository;

    public List<RoleResponseDto> listRoles(Long businessId, String status, String search) {
        return roleRepository.findByBusiness_IdAndDeletedAtIsNull(businessId)
            .stream()
            .filter(role -> matchesFilters(role, status, search))
            .map(this::toDto)
            .toList();
    }

    public RoleResponseDto getRoleById(Long businessId, Long roleId) {
        return toDto(getRoleOrThrow(businessId, roleId));
    }

    @Transactional
    public RoleResponseDto createRole(Long businessId, RoleCreateRequest request) {
        Business business = businessRepository.findById(businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Business", businessId));
        Role role = new Role();
        role.setBusiness(business);
        role.setActive(true);
        applyRequestToRole(role, request);
        return toDto(roleRepository.save(role));
    }

    @Transactional
    public RoleResponseDto updateRole(Long businessId, Long roleId, RoleCreateRequest request) {
        Role role = getRoleOrThrow(businessId, roleId);
        applyRequestToRole(role, request);
        return toDto(roleRepository.save(role));
    }

    @Transactional
    public void deactivateRole(Long businessId, Long roleId) {
        Role role = getRoleOrThrow(businessId, roleId);
        role.setActive(false);
        roleRepository.save(role);
    }

    private Role getRoleOrThrow(Long businessId, Long roleId) {
        return roleRepository.findByIdAndBusiness_IdAndDeletedAtIsNull(roleId, businessId)
            .orElseThrow(() -> new ResourceNotFoundException("Role", roleId));
    }

    private boolean matchesFilters(Role role, String status, String search) {
        if (status != null && !status.isEmpty()) {
            boolean isActive = "active".equalsIgnoreCase(status);
            if (role.isActive() != isActive) return false;
        }
        if (search != null && !search.isEmpty()) {
            String s = search.toLowerCase();
            boolean nameMatch = role.getName() != null && role.getName().toLowerCase().contains(s);
            boolean descMatch = role.getDescription() != null && role.getDescription().toLowerCase().contains(s);
            return nameMatch || descMatch;
        }
        return true;
    }

    private void applyRequestToRole(Role role, RoleCreateRequest request) {
        role.setName(request.name());
        role.setCode(request.code());
        role.setDescription(request.description());
        role.setColor(request.color());
        if (request.defaultRole() != null) role.setDefaultRole(request.defaultRole());
    }

    private RoleResponseDto toDto(Role role) {
        return new RoleResponseDto(
            role.getId(), role.getName(), role.getCode(),
            role.getDescription(), role.getColor(),
            role.isDefaultRole(), role.isActive());
    }
}
