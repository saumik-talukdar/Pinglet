package com.pinglet.pingletApi.user.api;

public record CreateUserCommand(
        String username,
        String email,
        String password
) {}
