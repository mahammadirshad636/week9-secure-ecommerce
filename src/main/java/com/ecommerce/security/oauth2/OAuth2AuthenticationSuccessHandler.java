package com.ecommerce.security.oauth2;

import com.ecommerce.model.entity.User;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.security.jwt.JwtTokenProvider;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        org.springframework.security.core.Authentication authentication) throws IOException, ServletException {
        OAuth2User user = (OAuth2User) authentication.getPrincipal();
        String email = (String) user.getAttributes().getOrDefault("email", user.getAttributes().get("login"));
        User localUser = userRepository.findByEmail(email).orElseThrow();

        var auth = new UsernamePasswordAuthenticationToken(
            localUser.getEmail(),
            null,
            localUser.getRoles().stream().map(r -> new SimpleGrantedAuthority(r.name())).collect(Collectors.toSet())
        );
        String access = jwtTokenProvider.createAccessToken(auth, localUser.getTenant().getTenantKey());
        String refresh = jwtTokenProvider.createRefreshToken(auth, localUser.getTenant().getTenantKey());

        response.setContentType("application/json");
        response.getWriter().write("{\"accessToken\":\"" + access + "\",\"refreshToken\":\"" + refresh + "\"}");
    }
}
