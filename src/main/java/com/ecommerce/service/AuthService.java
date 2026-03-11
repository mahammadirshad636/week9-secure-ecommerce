package com.ecommerce.service;

import com.ecommerce.model.dto.JwtResponse;
import com.ecommerce.model.dto.LoginRequest;
import com.ecommerce.model.entity.RefreshToken;
import com.ecommerce.model.entity.Role;
import com.ecommerce.model.entity.User;
import com.ecommerce.repository.RefreshTokenRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.audit.SecurityEvent;
import com.ecommerce.security.jwt.JwtTokenProvider;
import com.ecommerce.security.jwt.TokenBlacklistService;
import com.ecommerce.security.rate.ApiRateLimiter;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistService tokenBlacklistService;
    private final AuditService auditService;
    private final ApiRateLimiter apiRateLimiter;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public JwtResponse login(LoginRequest request, String ipAddress) {
        if (!apiRateLimiter.allowLoginAttempt()) {
            throw new IllegalStateException("Rate limit exceeded for login");
        }

        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );
        } catch (Exception ex) {
            handleFailedLogin(request.getEmail(), ipAddress);
            throw new BadCredentialsException("Invalid credentials");
        }

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();
        user.setFailedLoginAttempts(0);
        user.setAccountNonLocked(true);
        userRepository.save(user);

        String access = jwtTokenProvider.createAccessToken(authentication, user.getTenant().getTenantKey());
        String refresh = jwtTokenProvider.createRefreshToken(authentication, user.getTenant().getTenantKey());
        persistRefreshToken(refresh, user);

        auditService.log(SecurityEvent.builder()
            .eventType("AUTH_SUCCESS")
            .level("INFO")
            .username(user.getEmail())
            .tenantKey(user.getTenant().getTenantKey())
            .ipAddress(ipAddress)
            .details("Login successful")
            .build());

        Set<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toSet());
        return JwtResponse.builder()
            .accessToken(access)
            .refreshToken(refresh)
            .tokenType("Bearer")
            .expiresIn(900)
            .user(JwtResponse.UserProfile.builder()
                .id(user.getId())
                .email(user.getEmail())
                .roles(roles)
                .tenantId(user.getTenant().getTenantKey())
                .build())
            .build();
    }

    @Transactional
    public JwtResponse refresh(String refreshToken, String ipAddress) {
        if (!jwtTokenProvider.validateToken(refreshToken)
            || !"refresh".equals(jwtTokenProvider.getTokenType(refreshToken))) {
            throw new BadCredentialsException("Invalid refresh token");
        }

        RefreshToken stored = refreshTokenRepository.findByToken(refreshToken)
            .orElseThrow(() -> new BadCredentialsException("Refresh token not found"));

        if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
            throw new BadCredentialsException("Refresh token expired/revoked");
        }

        User user = userRepository.findByEmail(stored.getUsername()).orElseThrow();

        stored.setRevoked(true);
        refreshTokenRepository.save(stored);

        Authentication auth = new UsernamePasswordAuthenticationToken(
            user.getEmail(), null,
            user.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.name())).collect(Collectors.toSet())
        );

        String newAccess = jwtTokenProvider.createAccessToken(auth, user.getTenant().getTenantKey());
        String newRefresh = jwtTokenProvider.createRefreshToken(auth, user.getTenant().getTenantKey());
        persistRefreshToken(newRefresh, user);

        auditService.log(SecurityEvent.builder()
            .eventType("TOKEN_REFRESH")
            .level("INFO")
            .username(user.getEmail())
            .tenantKey(user.getTenant().getTenantKey())
            .ipAddress(ipAddress)
            .details("Refresh token rotated")
            .build());

        return JwtResponse.builder()
            .accessToken(newAccess)
            .refreshToken(newRefresh)
            .tokenType("Bearer")
            .expiresIn(900)
            .user(JwtResponse.UserProfile.builder()
                .id(user.getId())
                .email(user.getEmail())
                .roles(user.getRoles().stream().map(Role::name).collect(Collectors.toSet()))
                .tenantId(user.getTenant().getTenantKey())
                .build())
            .build();
    }

    @Transactional
    public void logout(String token, String ipAddress) {
        if (token != null && jwtTokenProvider.validateToken(token)) {
            tokenBlacklistService.blacklist(token, jwtTokenProvider.getExpirationDate(token).toInstant());
        }
        auditService.log(SecurityEvent.builder()
            .eventType("LOGOUT")
            .level("INFO")
            .ipAddress(ipAddress)
            .details("Logout executed")
            .build());
    }

    public String requestPasswordReset(String email) {
        userRepository.findByEmail(email).orElseThrow();
        return UUID.randomUUID().toString();
    }

    public boolean validatePasswordPolicy(String password) {
        if (password.length() < 8) return false;
        if (password.chars().noneMatch(Character::isUpperCase)) return false;
        if (password.chars().noneMatch(Character::isLowerCase)) return false;
        if (password.chars().noneMatch(Character::isDigit)) return false;
        return password.matches(".*[^a-zA-Z0-9].*");
    }

    private void persistRefreshToken(String refreshToken, User user) {
        RefreshToken entity = new RefreshToken();
        entity.setToken(refreshToken);
        entity.setUsername(user.getEmail());
        entity.setTenantKey(user.getTenant().getTenantKey());
        entity.setExpiresAt(jwtTokenProvider.getExpirationDate(refreshToken).toInstant());
        entity.setRevoked(false);
        refreshTokenRepository.save(entity);
    }

    private void handleFailedLogin(String email, String ipAddress) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= 5) {
                user.setAccountNonLocked(false);
            }
            userRepository.save(user);

            auditService.log(SecurityEvent.builder()
                .eventType("AUTH_FAILED")
                .level("WARN")
                .username(email)
                .tenantKey(user.getTenant().getTenantKey())
                .ipAddress(ipAddress)
                .details("Failed login")
                .build());
        });
    }
}
