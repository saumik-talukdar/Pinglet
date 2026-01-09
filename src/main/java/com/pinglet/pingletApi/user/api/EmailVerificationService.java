package com.pinglet.pingletApi.user.api;

import java.util.UUID;

public interface EmailVerificationService {

    void markEmailVerified(UUID userId);
}
