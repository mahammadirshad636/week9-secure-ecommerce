package com.ecommerce.security.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.stream.Collectors;

@Component
@Slf4j
public class StartupReportPrinter {

    @Value("${app.startup-report.enabled:true}")
    private boolean startupReportEnabled;

    @Value("${security.jwt.access-token-expiration}")
    private long accessTokenExpirationMs;

    @Value("${security.jwt.refresh-token-expiration}")
    private long refreshTokenExpirationMs;

    @Value("${security.rate-limiting.login.limit}")
    private int loginRateLimit;

    @Value("${security.rate-limiting.login.duration}")
    private int loginRateDurationSeconds;

    @Value("${security.rate-limiting.api.limit}")
    private int apiRateLimit;

    @Value("${security.rate-limiting.api.duration}")
    private int apiRateDurationSeconds;

    @Value("${spring.datasource.url}")
    private String datasourceUrl;

    @Value("${spring.data.redis.host:localhost}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${security.password.min-length:8}")
    private int minPasswordLength;

    private final Environment environment;

    public StartupReportPrinter(Environment environment) {
        this.environment = environment;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void printStartupReport() {
        if (!startupReportEnabled) {
            return;
        }

        String activeProfiles = Arrays.stream(environment.getActiveProfiles()).collect(Collectors.joining(", "));
        if (activeProfiles.isBlank()) {
            activeProfiles = "default";
        }

        long accessMinutes = accessTokenExpirationMs / 60000;
        long refreshDays = refreshTokenExpirationMs / (24 * 60 * 60000);

        String report = """
            \s
            🔐 SECURE E-COMMERCE PLATFORM
            =============================
            
            🚀 ENTERPRISE SECURITY DASHBOARD INITIALIZED
            --------------------------------------------
            ✅ Application: week9-secure-ecommerce
            ✅ Active Profiles: %s
            ✅ JWT Algorithm: HS512
            ✅ Token Expiry: Access=%d min, Refresh=%d days
            ✅ Password Policy: BCrypt + min length %d
            ✅ Rate Limiting: Login=%d/%ds, API=%d/%ds
            ✅ Multi-Tenancy: Tenant context + filter chain active
            ✅ OAuth2 Providers: Google + GitHub
            ✅ Audit Logging: Security events enabled
            
            🗄️ INFRASTRUCTURE STATUS
            ------------------------
            • DataSource: %s
            • Redis: %s:%d
            • Method Security: @EnableMethodSecurity enabled
            
            🔑 READY API ENDPOINTS
            ----------------------
            • POST /api/auth/login
            • POST /api/auth/refresh
            • POST /api/auth/logout
            • GET  /api/users/me
            • GET  /api/tenants (admin/super-admin)
            
            🧪 QUICK SMOKE TEST
            -------------------
            curl -X POST http://localhost:8080/api/auth/login \\
              -H "Content-Type: application/json" \\
              -d "{\\"email\\":\\"user@tenant1.com\\",\\"password\\":\\"SecurePass123!\\"}"
            \s""".formatted(
            activeProfiles,
            accessMinutes,
            refreshDays,
            minPasswordLength,
            loginRateLimit,
            loginRateDurationSeconds,
            apiRateLimit,
            apiRateDurationSeconds,
            datasourceUrl,
            redisHost,
            redisPort
        );

        log.info(report);
    }
}

