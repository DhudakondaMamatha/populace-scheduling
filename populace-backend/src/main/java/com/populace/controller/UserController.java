package com.populace.controller;

import com.populace.dto.request.RegisterRequest;
import com.populace.dto.response.UserResponse;
import com.populace.service.AuthService;
import com.populace.service.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final AuthService authService;

    @PostMapping("/manager")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createManager(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestBody RegisterRequest request) {
        RegisterRequest req = new RegisterRequest(null, request.email(), request.password(),
            request.firstName(), request.lastName(), request.phone(), "manager");
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(UserResponse.from(authService.createUserForBusiness(user.getBusinessId(), req)));
    }

    @PostMapping("/staff")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> createStaff(
            @AuthenticationPrincipal UserPrincipal user,
            @RequestBody RegisterRequest request) {
        RegisterRequest req = new RegisterRequest(null, request.email(), request.password(),
            request.firstName(), request.lastName(), request.phone(), "staff");
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(UserResponse.from(authService.createUserForBusiness(user.getBusinessId(), req)));
    }
}
