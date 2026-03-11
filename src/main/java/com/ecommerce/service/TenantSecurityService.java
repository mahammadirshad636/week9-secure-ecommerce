package com.ecommerce.service;

import com.ecommerce.model.entity.Product;
import com.ecommerce.model.entity.User;
import com.ecommerce.repository.ProductRepository;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.multitenancy.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("tenantSecurityService")
@RequiredArgsConstructor
public class TenantSecurityService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public boolean isCurrentUserTenantAdmin(Long tenantId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        return user != null
            && user.getTenant().getId().equals(tenantId)
            && user.getRoles().stream().anyMatch(r -> r.name().equals("ROLE_ADMIN") || r.name().equals("ROLE_VENDOR"));
    }

    public boolean hasAccessToProduct(Long productId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            return false;
        }
        User user = userRepository.findByEmail(auth.getName()).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);
        String tenantFromContext = TenantContext.getCurrentTenant();
        return user != null
            && product != null
            && product.getTenant().getId().equals(user.getTenant().getId())
            && (tenantFromContext == null || tenantFromContext.equals(user.getTenant().getTenantKey()));
    }
}
