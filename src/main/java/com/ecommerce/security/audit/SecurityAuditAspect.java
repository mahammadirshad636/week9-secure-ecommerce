package com.ecommerce.security.audit;

import com.ecommerce.service.AuditService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class SecurityAuditAspect {

    private final AuditService auditService;

    @AfterReturning("execution(* com.ecommerce.controller.AuthController.login(..))")
    public void auditLoginSuccess() {
        auditService.log(SecurityEvent.builder()
            .eventType("AUTH_SUCCESS")
            .level("INFO")
            .details("User successfully logged in")
            .build());
    }
}
