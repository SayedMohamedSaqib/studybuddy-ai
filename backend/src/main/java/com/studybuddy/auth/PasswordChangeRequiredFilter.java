package com.studybuddy.auth;

import java.io.IOException;
import java.util.Set;

import com.studybuddy.shared.error.ApiException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * A user with a temporary password (token claim pwc=true) may only see their profile, change
 * their password or log out. Everything else returns 403 PASSWORD_CHANGE_REQUIRED.
 * Not a @Component on purpose: it must run only inside the security chain.
 */
class PasswordChangeRequiredFilter extends OncePerRequestFilter {

    private static final Set<String> ALLOWED = Set.of(
            "/api/v1/auth/me", "/api/v1/auth/change-password", "/api/v1/auth/logout", "/api/v1/auth/refresh");

    private final HandlerExceptionResolver resolver;

    PasswordChangeRequiredFilter(HandlerExceptionResolver resolver) {
        this.resolver = resolver;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth instanceof JwtAuthenticationToken token
                && Boolean.TRUE.equals(token.getToken().getClaimAsBoolean("pwc"))
                && !ALLOWED.contains(request.getRequestURI())) {
            resolver.resolveException(request, response, null, ApiException.forbidden(
                    "PASSWORD_CHANGE_REQUIRED", "Please set a new password before continuing"));
            return;
        }
        chain.doFilter(request, response);
    }
}
