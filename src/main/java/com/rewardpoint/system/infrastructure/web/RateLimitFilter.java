package com.rewardpoint.system.infrastructure.web;

import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.infrastructure.observability.RewardMetrics;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final StringRedisTemplate redis;
    private final RewardProperties properties;
    private final RewardMetrics metrics;

    public RateLimitFilter(StringRedisTemplate redis, RewardProperties properties, RewardMetrics metrics) {
        this.redis = redis;
        this.properties = properties;
        this.metrics = metrics;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI().startsWith("/api/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String client = request.getRemoteAddr() == null ? "unknown" : request.getRemoteAddr();
        long window = System.currentTimeMillis() / WINDOW.toMillis();
        boolean read = "GET".equalsIgnoreCase(request.getMethod()) || "HEAD".equalsIgnoreCase(request.getMethod());
        long limit = read ? properties.getRateLimit().getReadsPerMinute() : properties.getRateLimit().getWritesPerMinute();
        String key = "reward:rate-limit:" + (read ? "read" : "write") + ":" + client + ":" + window;

        try {
            Long count = redis.opsForValue().increment(key);
            if (count != null && count == 1) {
                redis.expire(key, WINDOW);
            }
            if (count != null && count > limit) {
                metrics.rateLimited();
                response.setStatus(429);
                response.setHeader("Retry-After", "60");
                response.setContentType("application/problem+json");
                response.getWriter().write("{\"title\":\"Too Many Requests\",\"status\":429,\"code\":\"RATE_LIMIT_EXCEEDED\"}");
                return;
            }
        } catch (RuntimeException exception) {
            log.warn("Rate limiter unavailable; allowing request method={} path={}", request.getMethod(), request.getRequestURI());
        }
        filterChain.doFilter(request, response);
    }
}
