package com.ecommerce.model.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class JwtResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType;
    private long expiresIn;
    private UserProfile user;

    @Getter
    @Builder
    public static class UserProfile {
        private Long id;
        private String email;
        private Set<String> roles;
        private String tenantId;
    }
}
