package com.test.serverapp.dto.response;

/** Issued once per session, by login and register. */
public record AuthResponse(
        UserResponse user,
        String tokenType,
        String accessToken,
        String refreshToken,
        long accessTokenExpiration,
        long refreshTokenExpiration
) {
}
