package com.tattoo.studio.dto.auth;

import com.tattoo.studio.dto.user.UserResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user
) {
}
