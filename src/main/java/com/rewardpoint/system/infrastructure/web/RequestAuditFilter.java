package com.rewardpoint.system.infrastructure.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

@Component
@Order(Ordered.LOWEST_PRECEDENCE - 10)
public class RequestAuditFilter extends OncePerRequestFilter {

    private static final Logger AUDIT_LOG = LoggerFactory.getLogger("request.audit");
    private static final Pattern UUID_PATH_SEGMENT = Pattern.compile(
            "/[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {
        long startedAt = System.nanoTime();
        Throwable failure = null;
        try {
            filterChain.doFilter(request, response);
        } catch (ServletException | IOException | RuntimeException exception) {
            failure = exception;
            throw exception;
        } finally {
            writeAuditRecord(request, response, startedAt, failure);
        }
    }

    private void writeAuditRecord(
            HttpServletRequest request,
            HttpServletResponse response,
            long startedAt,
            Throwable failure) {
        int status = response.getStatus();
        String outcome = failure != null || status >= 500
                ? "ERROR"
                : status >= 400 ? "REJECTED" : "SUCCESS";
        long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startedAt);

        MDC.put("audit.operation", operation(request));
        MDC.put("audit.status", Integer.toString(status));
        MDC.put("audit.durationMs", Long.toString(durationMs));
        MDC.put("audit.userId", authenticatedUserId());
        MDC.put("audit.outcome", outcome);
        try {
            AUDIT_LOG.info("request.completed");
        } finally {
            MDC.remove("audit.operation");
            MDC.remove("audit.status");
            MDC.remove("audit.durationMs");
            MDC.remove("audit.userId");
            MDC.remove("audit.outcome");
        }
    }

    private String operation(HttpServletRequest request) {
        Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
        String route = pattern instanceof String matchingPattern
                ? matchingPattern
                : UUID_PATH_SEGMENT.matcher(request.getRequestURI()).replaceAll("/{id}");
        return sanitize(request.getMethod() + " " + route);
    }

    private String authenticatedUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || authentication.getName() == null) {
            return "anonymous";
        }
        try {
            return UUID.fromString(authentication.getName()).toString();
        } catch (IllegalArgumentException exception) {
            return "anonymous";
        }
    }

    private String sanitize(String value) {
        String safe = value.replaceAll("[^A-Za-z0-9_./{}-]", "_");
        return safe.length() <= 200 ? safe : safe.substring(0, 200);
    }
}
