package com.techcore.secureauth.service;

import com.techcore.secureauth.config.TokenManager;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
public class AuthenticationFilterService {

    private final TokenManager tokenManager;

    public AuthenticationFilterService(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    public WebFilter jwtAuthenticationFilter() {
        return (ServerWebExchange exchange, WebFilterChain chain) -> {
            String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return chain.filter(exchange);
            }
            String token = authHeader.substring(7);
            String username = tokenManager.getClaims(token).getSubject();
            if (username != null && tokenManager.isTokenValid(token, username)) {
                var auth = new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        username, null, List.of(new SimpleGrantedAuthority("ROLE_" + tokenManager.getClaims(token).get("role", String.class))));
                return chain.filter(exchange).contextWrite(ReactiveSecurityContextHolder.withAuthentication(auth));
            }
            return chain.filter(exchange);
        };
    }
}
