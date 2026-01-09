package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.api.EmailVerificationService;
import com.pinglet.pingletApi.user.api.UserPolicyChangedEvent;
import com.pinglet.pingletApi.user.entity.User;
import com.pinglet.pingletApi.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
class EmailVerificationServiceImpl implements EmailVerificationService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher publisher;

    @Override
    public void markEmailVerified(UUID userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (user.isEmailVerified()) return;

        user.setEmailVerified(true);
        userRepository.save(user);

        publisher.publishEvent(
                new UserPolicyChangedEvent(userId)
        );
    }
}
