package com.populace.controller;

import com.populace.dto.request.SiteCreateRequest;
import com.populace.dto.response.SiteResponseDto;
import com.populace.service.SiteService;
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
@RequestMapping("/api/sites")
public class SiteController {

    private final SiteService siteService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<List<SiteResponseDto>> listSites(@AuthenticationPrincipal UserPrincipal user) {
        return ResponseEntity.ok(siteService.listSites(user.getBusinessId(), null, null));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'STAFF')")
    public ResponseEntity<SiteResponseDto> getSite(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        return ResponseEntity.ok(siteService.getSiteById(user.getBusinessId(), id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<SiteResponseDto> createSite(@AuthenticationPrincipal UserPrincipal user, @Valid @RequestBody SiteCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(siteService.createSite(user.getBusinessId(), request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ResponseEntity<SiteResponseDto> updateSite(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id, @Valid @RequestBody SiteCreateRequest request) {
        return ResponseEntity.ok(siteService.updateSite(user.getBusinessId(), id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivateSite(@AuthenticationPrincipal UserPrincipal user, @PathVariable Long id) {
        siteService.deactivateSite(user.getBusinessId(), id);
        return ResponseEntity.noContent().build();
    }
}
