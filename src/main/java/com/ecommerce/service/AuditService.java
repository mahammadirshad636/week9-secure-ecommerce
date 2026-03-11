package com.ecommerce.service;

import com.ecommerce.model.entity.AuditLog;
import com.ecommerce.repository.AuditLogRepository;
import com.ecommerce.security.audit.SecurityEvent;
import com.ecommerce.security.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;

    public void log(SecurityEvent event) {
        AuditLog log = new AuditLog();
        log.setEventType(event.getEventType());
        log.setLevel(event.getLevel());
        log.setUsername(event.getUsername());
        log.setTenantKey(event.getTenantKey() != null ? event.getTenantKey() : TenantContext.getCurrentTenant());
        log.setIpAddress(event.getIpAddress());
        log.setDetails(event.getDetails());
        auditLogRepository.save(log);
    }
}
