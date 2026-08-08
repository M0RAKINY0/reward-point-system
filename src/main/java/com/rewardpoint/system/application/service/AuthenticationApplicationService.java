package com.rewardpoint.system.application.service;

import com.rewardpoint.system.application.command.AuthRequestMetadata;
import com.rewardpoint.system.application.exception.ConflictException;
import com.rewardpoint.system.application.exception.InvalidCredentialsException;
import com.rewardpoint.system.application.exception.InvalidRefreshTokenException;
import com.rewardpoint.system.application.port.out.AccessTokenPort;
import com.rewardpoint.system.application.port.out.AuthSessionRepositoryPort;
import com.rewardpoint.system.application.port.out.RefreshTokenRepositoryPort;
import com.rewardpoint.system.application.port.out.UserCredentialRepositoryPort;
import com.rewardpoint.system.application.port.out.UserRepositoryPort;
import com.rewardpoint.system.application.result.AuthTokenResult;
import com.rewardpoint.system.config.RewardSecurityProperties;
import com.rewardpoint.system.domain.auth.AuthSession;
import com.rewardpoint.system.domain.auth.RefreshToken;
import com.rewardpoint.system.domain.auth.UserCredential;
import com.rewardpoint.system.domain.user.User;
import com.rewardpoint.system.infrastructure.security.RefreshTokenGenerator;
import com.rewardpoint.system.infrastructure.security.RefreshTokenHasher;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class AuthenticationApplicationService {

    private final UserApplicationService userService;
    private final UserRepositoryPort userRepository;
    private final UserCredentialRepositoryPort credentials;
    private final AuthSessionRepositoryPort sessions;
    private final RefreshTokenRepositoryPort refreshTokens;
    private final AccessTokenPort accessTokens;
    private final PasswordEncoder passwordEncoder;
    private final RewardSecurityProperties properties;
    private final RefreshTokenGenerator refreshTokenGenerator;
    private final RefreshTokenHasher refreshTokenHasher;
    private final Clock clock;
    private final String dummyPasswordHash;

    public AuthenticationApplicationService(
            UserApplicationService userService,
            UserRepositoryPort userRepository,
            UserCredentialRepositoryPort credentials,
            AuthSessionRepositoryPort sessions,
            RefreshTokenRepositoryPort refreshTokens,
            AccessTokenPort accessTokens,
            PasswordEncoder passwordEncoder,
            RewardSecurityProperties properties,
            RefreshTokenGenerator refreshTokenGenerator,
            RefreshTokenHasher refreshTokenHasher,
            Clock clock) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.credentials = credentials;
        this.sessions = sessions;
        this.refreshTokens = refreshTokens;
        this.accessTokens = accessTokens;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
        this.refreshTokenGenerator = refreshTokenGenerator;
        this.refreshTokenHasher = refreshTokenHasher;
        this.clock = clock;
        this.dummyPasswordHash = passwordEncoder.encode("unusable-login-password");
    }

    @Transactional
    public User registerUser(String displayName, String email, String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        if (credentials.findByEmail(normalizedEmail).isPresent()) {
            throw new ConflictException("EMAIL_ALREADY_REGISTERED", "An account already exists for this email");
        }
        User user = userService.createUser(displayName.trim());
        credentials.save(UserCredential.create(
                user.id(), normalizedEmail, passwordEncoder.encode(rawPassword), clock));
        return user;
    }

    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthTokenResult login(String email, String rawPassword, AuthRequestMetadata metadata) {
        Instant now = Instant.now(clock);
        String normalizedEmail = normalizeEmail(email);
        UserCredential credential = credentials.findForUpdateByEmail(normalizedEmail).orElse(null);
        String storedHash = credential == null ? dummyPasswordHash : credential.passwordHash();
        boolean passwordMatches = passwordEncoder.matches(rawPassword == null ? "" : rawPassword, storedHash);

        if (credential == null || credential.isLocked(now) || !passwordMatches) {
            if (credential != null && !credential.isLocked(now) && !passwordMatches) {
                credentials.save(credential.recordFailedLogin(
                        now,
                        properties.getLogin().getMaxFailures(),
                        properties.getLogin().getLockoutDuration()));
            }
            throw new InvalidCredentialsException();
        }

        User user = userRepository.findById(credential.userId()).orElseThrow(InvalidCredentialsException::new);
        if (!"ACTIVE".equals(user.status())) {
            throw new InvalidCredentialsException();
        }

        credentials.save(credential.recordSuccessfulLogin(now));
        AuthSession session = AuthSession.start(
                user.id(), now, now.plus(properties.getSession().getMaxLifetime()),
                metadata == null ? null : metadata.userAgent(),
                metadata == null ? null : metadata.ipAddress());
        sessions.save(session);
        return issueTokens(session, now);
    }

    @Transactional(noRollbackFor = InvalidRefreshTokenException.class)
    public AuthTokenResult refresh(String rawRefreshToken, AuthRequestMetadata metadata) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new InvalidRefreshTokenException();
        }
        Instant now = Instant.now(clock);
        String hash = refreshTokenHasher.hash(rawRefreshToken);
        RefreshToken current = refreshTokens.findForUpdateByHash(hash)
                .orElseThrow(InvalidRefreshTokenException::new);
        AuthSession session = sessions.findForUpdate(current.sessionId())
                .orElseThrow(InvalidRefreshTokenException::new);

        if (!session.isActive(now) || !current.isActive(now)) {
            sessions.save(session.revoke(now, "REFRESH_TOKEN_REUSE_DETECTED"));
            throw new InvalidRefreshTokenException();
        }

        User user = userRepository.findById(current.userId()).orElseThrow(() -> {
            sessions.save(session.revoke(now, "USER_UNAVAILABLE"));
            return new InvalidRefreshTokenException();
        });
        if (!"ACTIVE".equals(user.status())) {
            sessions.save(session.revoke(now, "USER_INACTIVE"));
            throw new InvalidRefreshTokenException();
        }

        AuthSession touchedSession = session.touch(now);
        sessions.save(touchedSession);
        UUID replacementId = UUID.randomUUID();
        String replacementValue = refreshTokenGenerator.generate();
        Instant replacementExpiry = min(
                now.plus(properties.getRefreshToken().getTtl()),
                touchedSession.expiresAt());
        refreshTokens.save(current.markUsed(now, replacementId));
        refreshTokens.save(RefreshToken.issue(
                replacementId,
                touchedSession.id(),
                user.id(),
                refreshTokenHasher.hash(replacementValue),
                now,
                replacementExpiry));
        return issueTokens(touchedSession, now, replacementValue, replacementExpiry);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        refreshTokens.findForUpdateByHash(refreshTokenHasher.hash(rawRefreshToken))
                .flatMap(token -> sessions.findForUpdate(token.sessionId()))
                .ifPresent(session -> sessions.save(session.revoke(Instant.now(clock), "LOGOUT")));
    }

    @Transactional
    public void logoutAll(UUID userId) {
        sessions.revokeAllForUser(userId, "LOGOUT_ALL", Instant.now(clock));
    }

    private AuthTokenResult issueTokens(AuthSession session, Instant now) {
        String refreshValue = refreshTokenGenerator.generate();
        Instant refreshExpiry = min(now.plus(properties.getRefreshToken().getTtl()), session.expiresAt());
        refreshTokens.save(RefreshToken.issue(
                UUID.randomUUID(), session.id(), session.userId(),
                refreshTokenHasher.hash(refreshValue), now, refreshExpiry));
        return issueTokens(session, now, refreshValue, refreshExpiry);
    }

    private AuthTokenResult issueTokens(
            AuthSession session,
            Instant now,
            String refreshValue,
            Instant refreshExpiry) {
        AccessTokenPort.IssuedAccessToken accessToken = accessTokens.issue(session.userId(), session.id(), now);
        return new AuthTokenResult(
                session.userId(), accessToken.value(), accessToken.expiresAt(), refreshValue, refreshExpiry);
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            throw new InvalidCredentialsException();
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private Instant min(Instant left, Instant right) {
        return left.isBefore(right) ? left : right;
    }
}
