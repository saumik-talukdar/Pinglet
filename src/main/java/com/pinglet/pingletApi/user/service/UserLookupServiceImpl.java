package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.api.AuthUserView;
import com.pinglet.pingletApi.user.api.UserLookupService;
import com.pinglet.pingletApi.user.entity.User;
import com.pinglet.pingletApi.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserLookupServiceImpl implements UserLookupService {

    private final UserRepository userRepository;

    @Override
    public Optional<AuthUserView> getAuthUserById(UUID id) {
        return userRepository.findByIdAndDeletedFalse(id)
                .map(this::toAuthUserView);
    }

    @Override
    public Optional<AuthUserView> getAuthUserByUsername(String username) {
        return userRepository.findByUsernameAndDeletedFalse(username)
                .map(this::toAuthUserView);
    }

    @Override
    public Optional<AuthUserView> getAuthUserByEmail(String email) {
        return userRepository.findByEmailAndDeletedFalse(email)
                .map(this::toAuthUserView);
    }

    @Override
    public boolean existsByEmailAndDeletedFalse(String email) {
        return  userRepository.existsByEmailAndDeletedFalse(email);
    }

    @Override
    public boolean existsByUsernameAndDeletedFalse(String username) {
        return userRepository.existsByUsernameAndDeletedFalse(username);
    }

    private AuthUserView toAuthUserView(User user) {
        return new AuthUserView(
                user.getId(),
                user.getPasswordHash(),
                user.isEmailVerified(),
                user.isBanned(),
                user.isDeleted()
        );
    }
}
