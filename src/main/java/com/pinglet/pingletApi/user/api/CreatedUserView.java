package com.pinglet.pingletApi.user.api;

import java.util.UUID;

public record CreatedUserView(
        UUID id,
        String username,
        String email,
        boolean emailVerified,
        boolean banned
) {}
