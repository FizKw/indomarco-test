package com.test.serverapp.service;

import com.test.serverapp.config.JwtProperties;
import com.test.serverapp.dto.request.LoginRequest;
import com.test.serverapp.dto.request.RegisterRequest;
import com.test.serverapp.dto.response.AuthResponse;
import com.test.serverapp.dto.response.RefreshResponse;
import com.test.serverapp.error.DataConflictException;
import com.test.serverapp.error.DataNotFoundException;
import com.test.serverapp.mapper.UserMapper;
import com.test.serverapp.model.RefreshToken;
import com.test.serverapp.model.Role;
import com.test.serverapp.model.User;
import com.test.serverapp.repository.RoleRepository;
import com.test.serverapp.repository.UserRepository;
import com.test.serverapp.security.AppUserDetail;
import com.test.serverapp.security.UserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthService {

    private static final String DEFAULT_ROLE = "EMPLOYEE";

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final AuthenticationManager authenticationManager;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;
    private final JwtProperties jwtProperties;
    private final AuditService auditService;

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));

        User user = userRepository.findByEmailEager(request.email())
                .orElseThrow(() -> new DataNotFoundException("User not found: " + request.email()));

        return issue(user, httpRequest);
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DataConflictException("Email already registered: " + request.email());
        }

        Role role = roleRepository.findByName(DEFAULT_ROLE)
                .orElseThrow(() -> new DataNotFoundException("Role not found: " + DEFAULT_ROLE));

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRoles(Set.of(role));
        userRepository.save(user);
        auditService.record(AuditService.USER, user.getId(), AuditService.CREATE,
                userMapper.toResponse(user), new UserPrincipal(user.getId(), user.getEmail()));

        return issue(user, httpRequest);
    }

    public RefreshResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokenService.getValid(rawRefreshToken);

        return new RefreshResponse(
                jwtProperties.type(),
                jwtService.generateAccessToken(new AppUserDetail(stored.getUser())),
                jwtProperties.accessTokenExpiration());
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResponse issue(User user, HttpServletRequest httpRequest) {
        String accessToken = jwtService.generateAccessToken(new AppUserDetail(user));
        String refreshToken = refreshTokenService.generate(user, httpRequest);

        return new AuthResponse(
                userMapper.toResponse(user),
                jwtProperties.type(),
                accessToken,
                refreshToken,
                jwtProperties.accessTokenExpiration(),
                jwtProperties.refreshTokenExpiration());
    }
}
