package com.pinglet.pingletApi.user.controller;

import com.pinglet.pingletApi.user.dto.MyProfileResponse;
import com.pinglet.pingletApi.user.dto.PublicUserProfile;
import com.pinglet.pingletApi.user.entity.User;
import com.pinglet.pingletApi.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public MyProfileResponse me(Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();
        User user = userService.getUserById(userId);

        return new MyProfileResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified(),
                user.getCreatedAt()
        );
    }

    @GetMapping("/@{username}")
    public PublicUserProfile getUser(@PathVariable String username) {

        User user = userService.getPublicUserByUsername(username);

        return new PublicUserProfile(
                user.getId(),
                user.getUsername(),
                user.getCreatedAt()
        );
    }

    @DeleteMapping("/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMe(Authentication authentication) {

        UUID userId = (UUID) authentication.getPrincipal();
        userService.safeDelete(userId);
    }
}
