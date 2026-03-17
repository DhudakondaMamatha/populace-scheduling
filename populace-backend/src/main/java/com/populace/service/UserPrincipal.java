package com.populace.service;

import com.populace.domain.User;
import com.populace.domain.enums.PermissionLevel;
import com.populace.domain.enums.UserType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    private final Long id;
    private final Long businessId;
    private final String email;
    private final String password;
    private final UserType userType;
    private final PermissionLevel permissionLevel;
    private final boolean active;
    private final Collection<? extends GrantedAuthority> authorities;

    private UserPrincipal(Long id, Long businessId, String email, String password,
                          UserType userType, PermissionLevel permissionLevel,
                          boolean active,
                          Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.businessId = businessId;
        this.email = email;
        this.password = password;
        this.userType = userType;
        this.permissionLevel = permissionLevel;
        this.active = active;
        this.authorities = authorities;
    }

    public static UserPrincipal from(User user) {
        List<GrantedAuthority> authorities = List.of(
            new SimpleGrantedAuthority("ROLE_" + user.getUserType().name().toUpperCase()));

        return new UserPrincipal(
            user.getId(),
            user.getBusinessId(),
            user.getEmail(),
            user.getPasswordHash(),
            user.getUserType(),
            user.getPermissionLevel(),
            user.isActive(),
            authorities);
    }

    public Long getId() { return id; }
    public Long getBusinessId() { return businessId; }
    public UserType getUserType() { return userType; }
    public PermissionLevel getPermissionLevel() { return permissionLevel; }
    public boolean isAdmin() { return permissionLevel == PermissionLevel.ADMIN; }
    public boolean isManagerOrAbove() {
        return permissionLevel == PermissionLevel.ADMIN
            || permissionLevel == PermissionLevel.MANAGER;
    }
    public boolean isExecutorOrAbove() {
        return permissionLevel == PermissionLevel.ADMIN
            || permissionLevel == PermissionLevel.MANAGER
            || permissionLevel == PermissionLevel.EXECUTOR;
    }

    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }
    @Override public String getPassword() { return password; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return active; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return active; }
}
