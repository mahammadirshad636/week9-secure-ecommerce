package com.ecommerce.security.oauth2;

import com.ecommerce.model.entity.Role;
import com.ecommerce.model.entity.Tenant;
import com.ecommerce.model.entity.User;
import com.ecommerce.model.enums.UserStatus;
import com.ecommerce.repository.TenantRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);
        Map<String, Object> attributes = oAuth2User.getAttributes();
        String email = (String) attributes.getOrDefault("email", attributes.get("login"));
        if (email == null) {
            throw new OAuth2AuthenticationException("Email not provided by OAuth2 provider");
        }

        Tenant defaultTenant = tenantRepository.findByTenantKey("public")
            .orElseGet(() -> {
                Tenant t = new Tenant();
                t.setTenantKey("public");
                t.setName("Public Tenant");
                t.setActive(true);
                return tenantRepository.save(t);
            });

        userRepository.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPassword("oauth2-user");
            user.setTenant(defaultTenant);
            user.setStatus(UserStatus.ACTIVE);
            user.setProvider(userRequest.getClientRegistration().getRegistrationId());
            user.setProviderId(String.valueOf(attributes.getOrDefault("sub", attributes.get("id"))));
            Set<Role> roles = new HashSet<>();
            roles.add(Role.ROLE_CUSTOMER);
            user.setRoles(roles);
            return userRepository.save(user);
        });

        return new DefaultOAuth2User(oAuth2User.getAuthorities(), attributes, "email");
    }
}
