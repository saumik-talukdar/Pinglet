package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.api.UserPolicyLookup;
import com.pinglet.pingletApi.user.api.UserPolicyView;
import com.pinglet.pingletApi.user.entity.User;
import com.pinglet.pingletApi.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class UserPolicyLookupImpl implements UserPolicyLookup {

    private final UserRepository userRepository;

    @Override
    public UserPolicyView getPolicy(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return new UserPolicyView(
                user.isBanned(),
                user.isDeleted(),
                user.isEmailVerified()
        );
    }
}
