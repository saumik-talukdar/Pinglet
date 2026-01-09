package com.pinglet.pingletApi.auth.controller;

import com.pinglet.pingletApi.auth.dto.LoginRequest;
import com.pinglet.pingletApi.auth.dto.RefreshRequest;
import com.pinglet.pingletApi.auth.dto.SignupRequest;
import com.pinglet.pingletApi.auth.dto.TokenResponse;
import com.pinglet.pingletApi.auth.email.EmailVerificationService;
import com.pinglet.pingletApi.auth.service.AuthService;
import com.pinglet.pingletApi.user.api.CreateUserCommand;
import com.pinglet.pingletApi.user.api.CreatedUserView;
import com.pinglet.pingletApi.user.api.UserCreationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;
    private final UserCreationService userCreationService;
    private final EmailVerificationService emailVerificationService;

    @PostMapping("/signup")
    public ResponseEntity<CreatedUserView> signup(
            @RequestBody @Valid SignupRequest request
    ) {
        CreateUserCommand command = new CreateUserCommand(
                request.getUsername(),
                request.getEmail(),
                request.getPassword()
        );

        CreatedUserView user = userCreationService.createUser(command);
        String token = emailVerificationService.createToken(user.id());

        // send email (stub for now)
        log.info("Verification link: /auth/verify-email?token={}", token);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(user);
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(
            @RequestBody @Valid LoginRequest request
    ) {
        TokenResponse response = authService.login(
                request.getIdentifier(),   // username OR email
                request.getPassword(),
                request.getDeviceId()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    public ResponseEntity<TokenResponse> refresh(
            @RequestBody @Valid RefreshRequest request
    ) {
        TokenResponse response = authService.refresh(
                request.getRefreshToken()
        );

        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @RequestBody @Valid RefreshRequest request
    ) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/verify-email")
    public ResponseEntity<Void> verifyEmail(@RequestParam String token) {

        authService.verifyEmail(token);
        return ResponseEntity.noContent().build();
    }

}
