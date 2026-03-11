package com.ecommerce.service;

import com.ecommerce.model.entity.Tenant;
import com.ecommerce.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    public Tenant create(Tenant tenant) {
        return tenantRepository.save(tenant);
    }

    public List<Tenant> list() {
        return tenantRepository.findAll();
    }

    public Tenant get(Long id) {
        return tenantRepository.findById(id).orElseThrow();
    }

    public Tenant update(Long id, Tenant updates) {
        Tenant tenant = get(id);
        tenant.setName(updates.getName());
        tenant.setActive(updates.isActive());
        return tenantRepository.save(tenant);
    }
}
