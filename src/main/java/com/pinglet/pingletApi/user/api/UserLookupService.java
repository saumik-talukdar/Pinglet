package com.pinglet.pingletApi.user.api;

import java.util.Optional;
import java.util.UUID;

public interface UserLookupService {

    Optional<AuthUserView> getAuthUserById(UUID id);

    Optional<AuthUserView> getAuthUserByUsername(String username);

    Optional<AuthUserView> getAuthUserByEmail(String email);
    boolean existsByEmailAndDeletedFalse(String email);
    boolean existsByUsernameAndDeletedFalse(String username);
}

