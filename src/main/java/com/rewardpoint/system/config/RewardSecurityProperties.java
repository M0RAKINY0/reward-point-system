package com.rewardpoint.system.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "reward.security")
public class RewardSecurityProperties {

    private final Jwt jwt = new Jwt();
    private final Session session = new Session();
    private final RefreshToken refreshToken = new RefreshToken();
    private final RefreshCookie refreshCookie = new RefreshCookie();
    private final Login login = new Login();

    public Jwt getJwt() {
        return jwt;
    }

    public Session getSession() {
        return session;
    }

    public RefreshToken getRefreshToken() {
        return refreshToken;
    }

    public RefreshCookie getRefreshCookie() {
        return refreshCookie;
    }

    public Login getLogin() {
        return login;
    }

    public static class Jwt {
        private String secret;
        private Duration accessTokenTtl = Duration.ofMinutes(10);

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public Duration getAccessTokenTtl() {
            return accessTokenTtl;
        }

        public void setAccessTokenTtl(Duration accessTokenTtl) {
            this.accessTokenTtl = accessTokenTtl;
        }
    }

    public static class Session {
        private Duration maxLifetime = Duration.ofDays(30);

        public Duration getMaxLifetime() {
            return maxLifetime;
        }

        public void setMaxLifetime(Duration maxLifetime) {
            this.maxLifetime = maxLifetime;
        }
    }

    public static class RefreshToken {
        private Duration ttl = Duration.ofDays(30);

        public Duration getTtl() {
            return ttl;
        }

        public void setTtl(Duration ttl) {
            this.ttl = ttl;
        }
    }

    public static class RefreshCookie {
        private String name = "reward_refresh_token";
        private boolean secure = true;
        private String sameSite = "Strict";
        private String path = "/api/v1/auth";

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public boolean isSecure() {
            return secure;
        }

        public void setSecure(boolean secure) {
            this.secure = secure;
        }

        public String getSameSite() {
            return sameSite;
        }

        public void setSameSite(String sameSite) {
            this.sameSite = sameSite;
        }

        public String getPath() {
            return path;
        }

        public void setPath(String path) {
            this.path = path;
        }
    }

    public static class Login {
        private int maxFailures = 5;
        private Duration lockoutDuration = Duration.ofMinutes(15);

        public int getMaxFailures() {
            return maxFailures;
        }

        public void setMaxFailures(int maxFailures) {
            this.maxFailures = maxFailures;
        }

        public Duration getLockoutDuration() {
            return lockoutDuration;
        }

        public void setLockoutDuration(Duration lockoutDuration) {
            this.lockoutDuration = lockoutDuration;
        }
    }
}
