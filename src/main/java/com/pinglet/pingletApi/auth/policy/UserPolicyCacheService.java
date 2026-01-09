package com.pinglet.pingletApi.auth.policy;

import com.pinglet.pingletApi.user.api.UserPolicyLookup;
import com.pinglet.pingletApi.user.api.UserPolicyView;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserPolicyCacheService {

    private static final Duration TTL = Duration.ofSeconds(60);
    private static final String PREFIX = "user:policy:";

    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;
    private final UserPolicyLookup userPolicyLookup;

    public UserPolicyView getPolicy(UUID userId) {

        String key = key(userId);
        String cached = redis.opsForValue().get(key);

        if (cached != null) {
            return deserialize(cached);
        }

        UserPolicyView policy = userPolicyLookup.getPolicy(userId);
        redis.opsForValue().set(key, serialize(policy), TTL);

        return policy;
    }

    public void evict(UUID userId) {
        redis.delete(key(userId));
    }

    private String key(UUID userId) {
        return PREFIX + userId;
    }

    private String serialize(UserPolicyView policy) {
        try {
            return objectMapper.writeValueAsString(policy);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to serialize UserPolicyView", e);
        }
    }

    private UserPolicyView deserialize(String json) {
        try {
            return objectMapper.readValue(json, UserPolicyView.class);
        } catch (Exception e) {
            throw new IllegalStateException("Failed to deserialize UserPolicyView", e);
        }
    }
}

