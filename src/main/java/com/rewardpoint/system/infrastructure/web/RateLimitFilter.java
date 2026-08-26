package com.rewardpoint.system.infrastructure.web;

import com.rewardpoint.system.config.RewardProperties;
import com.rewardpoint.system.infrastructure.observability.RewardMetrics;
import com.rewardpoint.system.infrastructure.security.SecurityProblemWriter;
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
    private final SecurityProblemWriter problemWriter;

    public RateLimitFilter(
            StringRedisTemplate redis,
            RewardProperties properties,
            RewardMetrics metrics,
            SecurityProblemWriter problemWriter) {
        this.redis = redis;
        this.properties = properties;
        this.metrics = metrics;
        this.problemWriter = problemWriter;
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
        String path = request.getRequestURI();
        boolean login = "POST".equalsIgnoreCase(request.getMethod()) && path.endsWith("/auth/login");
        boolean registration = "POST".equalsIgnoreCase(request.getMethod()) && path.equals("/api/v1/users");
        String bucket = login ? "login" : registration ? "registration" : read ? "read" : "write";
        long limit = login
                ? properties.getRateLimit().getLoginPerMinute()
                : registration
                ? properties.getRateLimit().getRegistrationPerMinute()
                : read ? properties.getRateLimit().getReadsPerMinute() : properties.getRateLimit().getWritesPerMinute();
        String key = "reward:rate-limit:" + bucket + ":" + client + ":" + window;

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
            if (login || registration) {
                log.error("Authentication rate limiter unavailable; rejecting request method={} path={}",
                        request.getMethod(), request.getRequestURI(), exception);
                problemWriter.write(request, response, 503, "RATE_LIMITER_UNAVAILABLE",
                        "Authentication is temporarily unavailable");
                return;
            }
            log.warn("Rate limiter unavailable; allowing request method={} path={}",
                    request.getMethod(), request.getRequestURI());
        }
        filterChain.doFilter(request, response);
    }
}
