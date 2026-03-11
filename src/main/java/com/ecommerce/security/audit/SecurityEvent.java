package com.ecommerce.security.audit;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class SecurityEvent {
    private String eventType;
    private String level;
    private String username;
    private String tenantKey;
    private String ipAddress;
    private String details;
}
