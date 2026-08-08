package com.rewardpoint.system.infrastructure.security;

import com.rewardpoint.system.application.port.out.AccessTokenPort;
import com.rewardpoint.system.config.RewardSecurityProperties;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.UUID;

@Component
public class JwtAccessTokenAdapter implements AccessTokenPort {

    private final JwtEncoder encoder;
    private final RewardSecurityProperties properties;
    private final Clock clock;

    public JwtAccessTokenAdapter(JwtEncoder encoder, RewardSecurityProperties properties, Clock clock) {
        this.encoder = encoder;
        this.properties = properties;
        this.clock = clock;
    }

    @Override
    public IssuedAccessToken issue(UUID userId, UUID sessionId, Instant issuedAt) {
        Instant effectiveIssuedAt = issuedAt == null ? Instant.now(clock) : issuedAt;
        Instant expiresAt = effectiveIssuedAt.plus(properties.getJwt().getAccessTokenTtl());
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("reward-point-system")
                .subject(userId.toString())
                .issuedAt(effectiveIssuedAt)
                .expiresAt(expiresAt)
                .claim("sid", sessionId.toString())
                .claim("typ", "access")
                .claim("scope", "rewards:read rewards:write")
                .build();
        String value = encoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new IssuedAccessToken(value, expiresAt);
    }
}
