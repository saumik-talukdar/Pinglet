package com.pinglet.pingletApi.auth.event;

import com.pinglet.pingletApi.auth.policy.UserPolicyCacheService;
import com.pinglet.pingletApi.auth.token.RefreshTokenService;
import com.pinglet.pingletApi.user.api.UserPolicyChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserPolicyEventListener {

    private final UserPolicyCacheService cacheService;
    private final RefreshTokenService refreshTokenService;

    @EventListener
    public void onUserPolicyChanged(UserPolicyChangedEvent event) {
        cacheService.evict(event.userId());
        refreshTokenService.revokeAllForUser(event.userId());
    }
}
