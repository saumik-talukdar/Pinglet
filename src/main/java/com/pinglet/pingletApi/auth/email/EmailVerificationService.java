package com.pinglet.pingletApi.auth.email;

import com.pinglet.pingletApi.auth.exception.InvalidVerificationTokenException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailVerificationService {

    private static final Duration TTL = Duration.ofHours(24);
    private static final String PREFIX = "email:verify:";

    private final StringRedisTemplate redis;

    public String createToken(UUID userId) {

        String token = UUID.randomUUID().toString();

        redis.opsForValue().set(
                key(token),
                userId.toString(),
                TTL
        );

        return token;
    }

    public UUID validateToken(String token) {

        String userId = redis.opsForValue().get(key(token));
        if (userId == null) {
            throw new InvalidVerificationTokenException();
        }

        redis.delete(key(token));
        return UUID.fromString(userId);
    }

    private String key(String token) {
        return PREFIX + token;
    }
}
