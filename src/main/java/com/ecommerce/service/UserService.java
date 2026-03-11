package com.ecommerce.service;

import com.ecommerce.model.entity.Role;
import com.ecommerce.model.entity.User;
import com.ecommerce.model.dto.UserProfile;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserProfile getCurrentUserProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        User user = userRepository.findByEmail(email).orElseThrow();
        Set<String> roles = user.getRoles().stream().map(Role::name).collect(Collectors.toSet());

        return UserProfile.builder()
            .id(user.getId())
            .email(user.getEmail())
            .roles(roles)
            .tenantId(user.getTenant().getTenantKey())
            .build();
    }
}
