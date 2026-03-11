package com.ecommerce.model.dto;

import lombok.Builder;
import lombok.Getter;

import java.util.Set;

@Getter
@Builder
public class UserProfile {
    private Long id;
    private String email;
    private Set<String> roles;
    private String tenantId;
}
