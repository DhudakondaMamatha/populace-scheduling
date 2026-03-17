package com.populace.controller;

import com.populace.dto.request.StaffAssignmentRequest;
import com.populace.dto.request.StaffCreateRequest;
import com.populace.dto.request.StaffUpdateRequest;
import com.populace.dto.response.BulkUploadResponse;
import com.populace.dto.response.StaffResponseDto;
import com.populace.service.StaffBulkUploadService;
import com.populace.service.StaffService;
import com.populace.service.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/staff")
public class StaffController {

    private final StaffService staffService;
    private final StaffBulkUploadService bulkUploadService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<StaffResponseDto>> listStaff(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(staffService.listStaff(user.getBusinessId(), null, null, null, null, null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<StaffResponseDto> getStaff(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        return ResponseEntity.ok(staffService.getStaffById(user.getBusinessId(), id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponseDto> createStaff(@AuthenticationPrincipal UserPrincipal user, @Valid @RequestBody StaffCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(staffService.createStaff(user.getBusinessId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<StaffResponseDto> updateStaff(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id, @Valid @RequestBody StaffUpdateRequest request) {
        return ResponseEntity.ok(staffService.updateStaff(user.getBusinessId(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> terminateStaff(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        staffService.terminateStaff(user.getBusinessId(), id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponseDto> assignRoles(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id, @RequestBody List<Long> roleIds) {
        return ResponseEntity.ok(staffService.assignRoles(user.getBusinessId(), id, roleIds));
    }

    @PutMapping("/{id}/sites")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<StaffResponseDto> assignSites(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id, @RequestBody List<Long> siteIds) {
        return ResponseEntity.ok(staffService.assignSites(user.getBusinessId(), id, siteIds));
    }

    @PutMapping("/{id}/competence-levels")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<List<String>> updateCompetenceLevels(
            @AuthenticationPrincipal UserPrincipal user,
            @PathVariable Long id,
            @RequestBody StaffAssignmentRequest request) {
        return ResponseEntity.ok(staffService.updateCompetenceLevels(
            user.getBusinessId(), id,
            request.getIds().stream().map(String::valueOf).toList()));
    }

    @PostMapping("/bulk-upload")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BulkUploadResponse> bulkUpload(@AuthenticationPrincipal UserPrincipal user, @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(bulkUploadService.bulkUpload(user.getBusinessId(), file));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/bulk-upload/template")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadTemplate() {
        try {
            return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=staff_template.csv")
                .header("Content-Type", "text/csv")
                .body(bulkUploadService.generateCsvTemplate());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
