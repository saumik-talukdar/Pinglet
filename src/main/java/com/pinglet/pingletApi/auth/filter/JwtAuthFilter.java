package com.pinglet.pingletApi.auth.filter;

import com.pinglet.pingletApi.auth.policy.UserPolicyCacheService;
import com.pinglet.pingletApi.auth.token.JwtService;
import com.pinglet.pingletApi.user.api.UserPolicyView;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserPolicyCacheService userPolicyCacheService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        UUID userId;
        try {
            userId = jwtService.verifyAndExtractUserId(token);
        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Invalid token");
            return;
        }

        UserPolicyView policy = userPolicyCacheService.getPolicy(userId);

        if (policy.deleted()) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User deleted");
            return;
        }

        if (policy.banned()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "User banned");
            return;
        }

        if (!policy.emailVerified()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Email not verified");
            return;
        }

        // Authentication object (minimal)
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userId,
                        null,
                        List.of()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);

        filterChain.doFilter(request, response);
    }
}
