package com.ecommerce.security.config;

import com.ecommerce.model.entity.Role;
import com.ecommerce.model.entity.Tenant;
import com.ecommerce.model.entity.User;
import com.ecommerce.model.enums.UserStatus;
import com.ecommerce.repository.TenantRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DemoDataInitializer {

    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            Tenant tenant = tenantRepository.findByTenantKey("tenant1").orElseGet(() -> {
                Tenant t = new Tenant();
                t.setTenantKey("tenant1");
                t.setName("Tenant One");
                return tenantRepository.save(t);
            });

            if (userRepository.findByEmail("admin@tenant1.com").isEmpty()) {
                User admin = new User();
                admin.setEmail("admin@tenant1.com");
                admin.setPassword(passwordEncoder.encode("SecurePass123!"));
                admin.setStatus(UserStatus.ACTIVE);
                admin.setTenant(tenant);
                admin.setRoles(Set.of(Role.ROLE_ADMIN));
                userRepository.save(admin);
            }

            if (userRepository.findByEmail("user@tenant1.com").isEmpty()) {
                User user = new User();
                user.setEmail("user@tenant1.com");
                user.setPassword(passwordEncoder.encode("SecurePass123!"));
                user.setStatus(UserStatus.ACTIVE);
                user.setTenant(tenant);
                user.setRoles(Set.of(Role.ROLE_CUSTOMER));
                userRepository.save(user);
            }
        };
    }
}
