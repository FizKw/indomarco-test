package com.test.serverapp.service;

import com.test.serverapp.config.JwtProperties;
import com.test.serverapp.error.InvalidCredentialException;
import com.test.serverapp.model.RefreshToken;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.RefreshTokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    /** The raw value goes to the client; only its hash reaches the database. */
    @Transactional
    public String generate(User user, HttpServletRequest request) {
        String raw = UUID.randomUUID().toString();

        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setTokenHash(hash(raw));
        refreshToken.setDeviceInfo(request.getHeader("User-Agent"));
        refreshToken.setIpAddress(request.getRemoteAddr());
        refreshToken.setExpiresAt(LocalDateTime.now().plusNanos(jwtProperties.refreshTokenExpiration() * 1_000_000));
        refreshToken.setUser(user);
        refreshTokenRepository.save(refreshToken);

        return raw;
    }

    public RefreshToken getValid(String raw) {
        return refreshTokenRepository.findByTokenHash(hash(raw))
                .filter(token -> token.getExpiresAt().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new InvalidCredentialException("Invalid refresh token"));
    }

    /** Logout is idempotent: an unknown or already used token still ends as "gone". */
    @Transactional
    public void revoke(String raw) {
        refreshTokenRepository.findByTokenHash(hash(raw)).ifPresent(refreshTokenRepository::delete);
    }

    private String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
