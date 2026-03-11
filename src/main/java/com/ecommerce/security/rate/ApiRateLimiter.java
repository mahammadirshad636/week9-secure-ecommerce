package com.ecommerce.security.rate;

import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class ApiRateLimiter {

    private final RateLimiter loginRateLimiter;
    private final RateLimiter apiRateLimiter;

    public ApiRateLimiter(@Value("${security.rate-limiting.login.limit}") int loginLimit,
                          @Value("${security.rate-limiting.login.duration}") int loginDurationSeconds,
                          @Value("${security.rate-limiting.api.limit}") int apiLimit,
                          @Value("${security.rate-limiting.api.duration}") int apiDurationSeconds) {
        RateLimiterRegistry registry = RateLimiterRegistry.ofDefaults();

        this.loginRateLimiter = registry.rateLimiter("login", RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofSeconds(loginDurationSeconds))
            .limitForPeriod(loginLimit)
            .timeoutDuration(Duration.ZERO)
            .build());

        this.apiRateLimiter = registry.rateLimiter("api", RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofSeconds(apiDurationSeconds))
            .limitForPeriod(apiLimit)
            .timeoutDuration(Duration.ZERO)
            .build());
    }

    public boolean allowLoginAttempt() {
        return loginRateLimiter.acquirePermission();
    }

    public boolean allowApiCall() {
        return apiRateLimiter.acquirePermission();
    }
}
