package com.pinglet.pingletApi.auth.service;

import com.pinglet.pingletApi.auth.dto.TokenResponse;
import com.pinglet.pingletApi.auth.exception.*;
import com.pinglet.pingletApi.auth.token.JwtService;
import com.pinglet.pingletApi.auth.token.RefreshTokenService;
import com.pinglet.pingletApi.user.api.AuthUserView;
import com.pinglet.pingletApi.auth.email.EmailVerificationService;
import com.pinglet.pingletApi.user.api.UserLookupService;
import lombok.RequiredArgsConstructor;
import org.mindrot.jbcrypt.BCrypt;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserLookupService userLookupService;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final EmailVerificationService  emailVerificationService;
    private final com.pinglet.pingletApi.user.api.EmailVerificationService userEmailVerification;

    @Override
    public TokenResponse login(String identifier, String password, String deviceId) {

        AuthUserView user = findByIdentifier(identifier);

        if (user == null) {
            throw new InvalidCredentialsException();
        }

        if (user.banned()) {
            throw new UserBannedException();
        }

        if (!user.emailVerified()) {
            throw new EmailNotVerifiedException();
        }

        if (!BCrypt.checkpw(password, user.passwordHash())) {
            throw new InvalidCredentialsException();
        }

        String accessToken = jwtService.generateAccessToken(user.id());
        String refreshToken = refreshTokenService.create(user.id(), deviceId);

        return new TokenResponse(accessToken, refreshToken);
    }

    @Override
    public void verifyEmail(String token) {

        UUID userId = emailVerificationService.validateToken(token);

        userEmailVerification.markEmailVerified(userId);
    }

    @Override
    public TokenResponse refresh(String refreshToken) {

        UUID userId = refreshTokenService.validate(refreshToken);

        AuthUserView user = userLookupService.getAuthUserById(userId)
                .orElseThrow(InvalidSessionException::new);

        if (user.banned() || !user.emailVerified()) {
            refreshTokenService.revokeAllForUser(userId);
            throw new AccessDeniedException();
        }

        String newRefreshToken = refreshTokenService.rotate(refreshToken);
        String newAccessToken = jwtService.generateAccessToken(userId);

        return new TokenResponse(newAccessToken, newRefreshToken);
    }

    @Override
    public void logout(String refreshToken) {
        refreshTokenService.revoke(refreshToken);
    }

    private AuthUserView findByIdentifier(String identifier) {
        if (identifier.contains("@")) {
            return userLookupService.getAuthUserByEmail(identifier).orElse(null);
        }
        return userLookupService.getAuthUserByUsername(identifier).orElse(null);
    }
}
