package com.pinglet.pingletApi.user.dto;

import java.time.Instant;
import java.util.UUID;

public record MyProfileResponse(
        UUID id,
        String username,
        String email,
        boolean emailVerified,
        Instant createdAt
) {}
