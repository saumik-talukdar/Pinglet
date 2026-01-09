package com.pinglet.pingletApi.auth.service;

import com.pinglet.pingletApi.auth.dto.TokenResponse;

public interface AuthService {

    TokenResponse login(String identifier, String password, String deviceId);

    TokenResponse refresh(String refreshToken);

    void logout(String refreshToken);

    void verifyEmail(String token);
}

