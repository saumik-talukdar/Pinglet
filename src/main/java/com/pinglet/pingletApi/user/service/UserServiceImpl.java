package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.api.UserPolicyChangedEvent;
import com.pinglet.pingletApi.user.entity.User;
import com.pinglet.pingletApi.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Override
    public User createUser(String username, String email, String rawPassword) {

        if (userRepository.existsByUsernameAndDeletedFalse(username)) {
            throw new IllegalArgumentException("Username already taken");
        }

        if (userRepository.existsByEmailAndDeletedFalse(email)) {
            throw new IllegalArgumentException("Email already registered");
        }

        String passwordHash = BCrypt.hashpw(rawPassword, BCrypt.gensalt());

        User user = new User(
                UUID.randomUUID(),
                username,
                email,
                passwordHash,
                false,
                false,
                false,
                Instant.now()
        );

        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(UUID id) {
        return userRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public User getPublicUserByUsername(String username) {
        return userRepository.findByUsernameAndDeletedFalse(username)
                .orElseThrow(() -> new IllegalArgumentException("Username not found"));
    }

    @Override
    public void safeDelete(UUID userId) {

        User user = userRepository.findByIdAndDeletedFalse(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        user.setDeleted(true);
        userRepository.save(user);

        // ANNOUNCE change
        applicationEventPublisher.publishEvent(
                new UserPolicyChangedEvent(userId)
        );
    }
}
