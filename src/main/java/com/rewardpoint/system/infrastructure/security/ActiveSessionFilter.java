package com.rewardpoint.system.infrastructure.security;

import com.rewardpoint.system.application.port.out.AuthSessionRepositoryPort;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class ActiveSessionFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ActiveSessionFilter.class);

    private final AuthSessionRepositoryPort sessions;
    private final SecurityProblemWriter problemWriter;
    private final Clock clock;

    public ActiveSessionFilter(
            AuthSessionRepositoryPort sessions,
            SecurityProblemWriter problemWriter,
            Clock clock) {
        this.sessions = sessions;
        this.problemWriter = problemWriter;
        this.clock = clock;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/api/v1/auth/")
                && !request.getRequestURI().endsWith("/logout-all");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)) {
            filterChain.doFilter(request, response);
            return;
        }

        String sessionId = jwtAuthentication.getToken().getClaimAsString("sid");
        try {
            boolean active = sessionId != null
                    && sessions.isActive(UUID.fromString(sessionId), Instant.now(clock));
            if (!active) {
                SecurityContextHolder.clearContext();
                problemWriter.write(request, response, 401, "SESSION_REVOKED", "The authentication session is no longer active");
                return;
            }
        } catch (IllegalArgumentException exception) {
            SecurityContextHolder.clearContext();
            problemWriter.write(request, response, 401, "INVALID_SESSION", "The access token session is invalid");
            return;
        } catch (RuntimeException exception) {
            log.error("Unable to verify authentication session", exception);
            SecurityContextHolder.clearContext();
            problemWriter.write(request, response, 503, "AUTH_SESSION_UNAVAILABLE", "Authentication is temporarily unavailable");
            return;
        }
        filterChain.doFilter(request, response);
    }
}
