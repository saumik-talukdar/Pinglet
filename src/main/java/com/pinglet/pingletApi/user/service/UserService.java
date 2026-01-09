package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.entity.User;

import java.util.UUID;

public interface UserService {

    User createUser(String username, String email, String rawPassword);

    User getUserById(UUID id);

    User getPublicUserByUsername(String username);

    void safeDelete(UUID id);
}
