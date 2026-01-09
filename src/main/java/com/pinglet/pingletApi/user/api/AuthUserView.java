package com.pinglet.pingletApi.user.api;

import java.util.UUID;

public record AuthUserView(
        UUID id,
        String passwordHash,
        boolean emailVerified,
        boolean banned,
        boolean deleted
) {}