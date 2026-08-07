package com.rewardpoint.system.infrastructure.web;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@Order(Ordered.LOWEST_PRECEDENCE)
public class HttpMetricsFilter extends OncePerRequestFilter {

    private final MeterRegistry registry;

    public HttpMetricsFilter(MeterRegistry registry) {
        this.registry = registry;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        Timer.Sample sample = Timer.start(registry);
        try {
            filterChain.doFilter(request, response);
        } finally {
            String route = request.getRequestURI().startsWith("/api/v1") ? "/api/v1" : request.getRequestURI();
            sample.stop(Timer.builder("reward.http.requests")
                    .description("HTTP request duration")
                    .tag("method", request.getMethod())
                    .tag("route", route)
                    .tag("status", Integer.toString(response.getStatus()))
                    .register(registry));
        }
    }
}
