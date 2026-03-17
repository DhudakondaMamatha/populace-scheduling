package com.populace.dto.response;

import com.populace.domain.User;

public record LoginResponse(
    String token,
    UserResponse user
) {
    public static LoginResponse of(String token, User user) {
        return new LoginResponse(token, UserResponse.from(user));
    }
}
