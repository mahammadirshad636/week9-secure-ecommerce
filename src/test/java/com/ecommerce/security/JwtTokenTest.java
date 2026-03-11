package com.ecommerce.security;

import com.ecommerce.model.entity.Role;
import com.ecommerce.security.jwt.JwtTokenProvider;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class JwtTokenTest {

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Test
    void shouldCreateAndValidateAccessToken() {
        var auth = new UsernamePasswordAuthenticationToken(
            "user@tenant1.com",
            null,
            Set.of(new SimpleGrantedAuthority(Role.ROLE_CUSTOMER.name()))
        );

        String token = jwtTokenProvider.createAccessToken(auth, "tenant1");

        assertThat(jwtTokenProvider.validateToken(token)).isTrue();
        assertThat(jwtTokenProvider.getTenantId(token)).isEqualTo("tenant1");
        assertThat(jwtTokenProvider.getUsername(token)).isEqualTo("user@tenant1.com");
        assertThat(jwtTokenProvider.getTokenType(token)).isEqualTo("access");
    }
}
