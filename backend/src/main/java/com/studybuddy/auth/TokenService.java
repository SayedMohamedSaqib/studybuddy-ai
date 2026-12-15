package com.studybuddy.auth;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import com.studybuddy.shared.config.AppProperties;
import com.studybuddy.shared.error.ApiException;
import com.studybuddy.user.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Issues access JWTs and creates, rotates and revokes refresh tokens. */
@Service
public class TokenService {

    private final JwtEncoder encoder;
    private final RefreshTokenRepository refreshTokens;
    private final AppProperties props;
    private final Clock clock;
    private final SecureRandom random = new SecureRandom();

    public TokenService(JwtEncoder encoder, RefreshTokenRepository refreshTokens, AppProperties props, Clock clock) {
        this.encoder = encoder;
        this.refreshTokens = refreshTokens;
        this.props = props;
        this.clock = clock;
    }

    public String issueAccessToken(User user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(props.jwt().issuer())
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiresAt(now.plus(props.jwt().accessTtl()))
                .id(UUID.randomUUID().toString())
                .claim("sch", user.getSchoolId().toString())
                .claim("role", user.getRole().name())
                .claim("pwc", user.isMustChangePassword())
                .claim("name", user.getFullName())
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    public long accessTokenSeconds() {
        return props.jwt().accessTtl().toSeconds();
    }

    /** Creates a refresh token and returns the raw value (only ever sent to the browser cookie). */
    @Transactional
    public String createRefreshToken(UUID userId, UUID familyId, String userAgent, String ip) {
        String raw = newRawToken();
        refreshTokens.save(new RefreshToken(userId, familyId, hash(raw),
                clock.instant().plus(props.jwt().refreshTtl()), userAgent, ip));
        return raw;
    }

    /**
     * Exchanges a refresh token for a new one (rotation). Re-using an already-rotated token means it
     * was probably stolen, so the whole login family is revoked. noRollbackFor keeps that revocation
     * even though we then throw.
     */
    @Transactional(noRollbackFor = ApiException.class)
    public Rotation rotate(String raw, String userAgent, String ip) {
        Instant now = clock.instant();
        RefreshToken current = refreshTokens.findByTokenHash(hash(raw))
                .orElseThrow(TokenService::sessionExpired);
        if (current.isRevoked()) {
            refreshTokens.revokeFamily(current.getFamilyId(), now);
            throw sessionExpired();
        }
        if (current.isExpiredAt(now)) {
            throw sessionExpired();
        }
        String newRaw = newRawToken();
        RefreshToken next = refreshTokens.save(new RefreshToken(current.getUserId(), current.getFamilyId(),
                hash(newRaw), now.plus(props.jwt().refreshTtl()), userAgent, ip));
        current.revoke(now, next.getId());
        return new Rotation(current.getUserId(), newRaw);
    }

    @Transactional
    public void revoke(String raw) {
        refreshTokens.findByTokenHash(hash(raw)).ifPresent(t -> {
            if (!t.isRevoked()) {
                t.revoke(clock.instant(), null);
            }
        });
    }

    @Transactional
    public void revokeAllForUser(UUID userId) {
        refreshTokens.revokeAllForUser(userId, clock.instant());
    }

    public record Rotation(UUID userId, String newRefreshToken) {}

    private String newRawToken() {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String raw) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(raw.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    private static ApiException sessionExpired() {
        return ApiException.unauthorized("SESSION_EXPIRED", "Your session has expired. Please sign in again.");
    }
}
