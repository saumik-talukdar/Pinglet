package com.pinglet.pingletApi.user.dto;

import java.time.Instant;
import java.util.UUID;

public record PublicUserProfile(
        UUID id,
        String username,
        Instant createdAt
) {}

