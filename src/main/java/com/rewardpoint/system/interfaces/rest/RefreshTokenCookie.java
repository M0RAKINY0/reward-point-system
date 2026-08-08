package com.rewardpoint.system.interfaces.rest;

import com.rewardpoint.system.config.RewardSecurityProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RefreshTokenCookie {

    private final RewardSecurityProperties properties;

    public RefreshTokenCookie(RewardSecurityProperties properties) {
        this.properties = properties;
    }

    public String read(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return null;
        }
        String expectedName = properties.getRefreshCookie().getName();
        for (Cookie cookie : request.getCookies()) {
            if (expectedName.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }
        return null;
    }

    public void set(HttpServletResponse response, String token, Duration maxAge) {
        ResponseCookie cookie = baseCookie(token)
                .maxAge(maxAge.isNegative() ? Duration.ZERO : maxAge)
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    public void clear(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, baseCookie("").maxAge(Duration.ZERO).build().toString());
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String value) {
        return ResponseCookie.from(properties.getRefreshCookie().getName(), value)
                .httpOnly(true)
                .secure(properties.getRefreshCookie().isSecure())
                .sameSite(properties.getRefreshCookie().getSameSite())
                .path(properties.getRefreshCookie().getPath());
    }
}
