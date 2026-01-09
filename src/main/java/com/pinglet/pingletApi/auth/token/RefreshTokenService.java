package com.pinglet.pingletApi.auth.token;

import com.pinglet.pingletApi.auth.exception.InvalidSessionException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final Duration REFRESH_TOKEN_TTL = Duration.ofDays(14);

    private static final String TOKEN_PREFIX = "refresh:token:";
    private static final String USER_PREFIX  = "refresh:user:";

    private final StringRedisTemplate redis;

    /* =========================
       Create
       ========================= */

    /**
     * Create and store a new refresh token (per device).
     */
    public String create(UUID userId, String deviceId) {

        String tokenId = UUID.randomUUID().toString();
        String value = userId + ":" + deviceId;

        // refresh:token:{tokenId} -> userId:deviceId
        redis.opsForValue().set(
                tokenKey(tokenId),
                value,
                REFRESH_TOKEN_TTL
        );

        // refresh:user:{userId} -> SET(tokenId)
        redis.opsForSet().add(userKey(userId), tokenId);

        // set TTL only once (avoid extending indefinitely)
        if (Boolean.FALSE.equals(redis.hasKey(userKey(userId)))) {
            redis.expire(userKey(userId), REFRESH_TOKEN_TTL);
        }

        return tokenId;
    }

    /* =========================
       Validate
       ========================= */

    /**
     * Validate refresh token and return associated userId.
     * Does NOT rotate token.
     */
    public UUID validate(String refreshToken) {

        String value = redis.opsForValue().get(tokenKey(refreshToken));

        if (value == null) {
            throw new InvalidSessionException();
        }

        String[] parts = value.split(":");
        if (parts.length != 2) {
            redis.delete(tokenKey(refreshToken));
            throw new InvalidSessionException();
        }

        return UUID.fromString(parts[0]);
    }

    /* =========================
       Rotate
       ========================= */

    /**
     * Rotate refresh token.
     * Old token is deleted, new one is created.
     */
    public String rotate(String refreshToken) {

        String value = redis.opsForValue().get(tokenKey(refreshToken));

        if (value == null) {
            throw new InvalidSessionException();
        }

        String[] parts = value.split(":");
        if (parts.length != 2) {
            redis.delete(tokenKey(refreshToken));
            throw new InvalidSessionException();
        }

        UUID userId = UUID.fromString(parts[0]);
        String deviceId = parts[1];

        // remove old token
        redis.delete(tokenKey(refreshToken));
        redis.opsForSet().remove(userKey(userId), refreshToken);

        // create new token
        return create(userId, deviceId);
    }

    /* =========================
       Revoke
       ========================= */

    /**
     * Revoke a single refresh token (logout from one device).
     */
    public void revoke(String refreshToken) {

        String value = redis.opsForValue().get(tokenKey(refreshToken));
        if (value == null) return;

        String[] parts = value.split(":");
        if (parts.length == 2) {
            UUID userId = UUID.fromString(parts[0]);
            redis.opsForSet().remove(userKey(userId), refreshToken);
        }

        redis.delete(tokenKey(refreshToken));
    }

    /**
     * Revoke ALL refresh tokens for a user.
     * Used for:
     * - user deleted
     * - user banned
     * - email unverified
     * - password reset
     */
    public void revokeAllForUser(UUID userId) {

        Set<String> tokens = redis.opsForSet().members(userKey(userId));
        if (tokens == null || tokens.isEmpty()) return;

        for (String token : tokens) {
            redis.delete(tokenKey(token));
        }

        redis.delete(userKey(userId));
    }

    /* =========================
       Redis key helpers
       ========================= */

    private String tokenKey(String tokenId) {
        return TOKEN_PREFIX + tokenId;
    }

    private String userKey(UUID userId) {
        return USER_PREFIX + userId;
    }
}
