package com.test.serverapp.dto.response;

/** Renewal only mints a new access token; the refresh token stays as it was issued at login. */
public record RefreshResponse(
        String tokenType,
        String accessToken,
        long accessTokenExpiration
) {
}
