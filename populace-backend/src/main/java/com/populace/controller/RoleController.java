package com.populace.controller;

import com.populace.dto.request.RoleCreateRequest;
import com.populace.dto.response.RoleResponseDto;
import com.populace.service.RoleService;
import com.populace.service.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<RoleResponseDto>> listRoles(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(roleService.listRoles(user.getBusinessId(), null, null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<RoleResponseDto> getRole(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        return ResponseEntity.ok(roleService.getRoleById(user.getBusinessId(), id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoleResponseDto> createRole(@AuthenticationPrincipal UserPrincipal user, @Valid @RequestBody RoleCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roleService.createRole(user.getBusinessId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<RoleResponseDto> updateRole(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id, @Valid @RequestBody RoleCreateRequest request) {
        return ResponseEntity.ok(roleService.updateRole(user.getBusinessId(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateRole(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        roleService.deactivateRole(user.getBusinessId(), id);
        return ResponseEntity.noContent().build();
    }
}
