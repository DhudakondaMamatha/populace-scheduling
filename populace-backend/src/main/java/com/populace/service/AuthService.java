package com.populace.service;

import com.populace.auth.jwt.JwtTokenProvider;
import com.populace.common.exception.ValidationException;
import com.populace.domain.Business;
import com.populace.domain.User;
import com.populace.domain.enums.PermissionLevel;
import com.populace.domain.enums.UserType;
import com.populace.dto.request.LoginRequest;
import com.populace.dto.request.RegisterRequest;
import com.populace.dto.response.LoginResponse;
import com.populace.dto.response.UserResponse;
import com.populace.repository.BusinessRepository;
import com.populace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@RequiredArgsConstructor
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UserRepository userRepository;
    private final BusinessRepository businessRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ValidationException("User not found"));
        return UserResponse.from(user);
    }

    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmailAndDeletedAtIsNull(request.email())
            .orElseThrow(() -> new ValidationException("Invalid email or password"));

        if (!user.isActive()) throw new ValidationException("Account is inactive");

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash()))
            throw new ValidationException("Invalid email or password");

        user.setLastLoginAt(Instant.now());
        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getId(), user.getBusinessId(), user.getEmail());
        log.info("User logged in. userId={} businessId={}", user.getId(), user.getBusinessId());
        return LoginResponse.of(token, user);
    }

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.findByEmailAndDeletedAtIsNull(request.email()).isPresent())
            throw new ValidationException("email", "Email already registered");

        Business business = createBusiness(request);
        User user = createAdminUser(request, business);

        String token = tokenProvider.generateToken(user.getId(), business.getId(), user.getEmail());
        log.info("New business registered. businessId={} userId={}", business.getId(), user.getId());
        return LoginResponse.of(token, user);
    }

    private Business createBusiness(RegisterRequest request) {
        Business business = new Business();
        business.setName(request.businessName());
        business.setEmail(request.email());
        return businessRepository.save(business);
    }

    private User createAdminUser(RegisterRequest request, Business business) {
        User user = new User();
        user.setBusiness(business);
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setUserType(UserType.admin);
        user.setPermissionLevel(PermissionLevel.ADMIN);
        user.setActive(true);
        return userRepository.save(user);
    }

    @Transactional
    public User createUserForBusiness(Long businessId, RegisterRequest request) {
        Business business = businessRepository.findById(businessId)
            .orElseThrow(() -> new ValidationException("Business not found"));

        if (userRepository.existsByBusiness_IdAndEmail(businessId, request.email()))
            throw new ValidationException("Email already exists for this business");

        User user = new User();
        user.setBusiness(business);
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());

        UserType userType = UserType.valueOf(request.userType().toLowerCase());
        user.setUserType(userType);

        PermissionLevel permissionLevel = switch (userType) {
            case admin   -> PermissionLevel.ADMIN;
            case manager -> PermissionLevel.MANAGER;
            case staff   -> PermissionLevel.VIEWER;
            default      -> PermissionLevel.VIEWER;
        };
        user.setPermissionLevel(permissionLevel);
        user.setActive(true);
        return userRepository.save(user);
    }
}
