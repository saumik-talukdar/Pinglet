package com.pinglet.pingletApi.user.service;

import com.pinglet.pingletApi.user.api.CreateUserCommand;
import com.pinglet.pingletApi.user.api.CreatedUserView;
import com.pinglet.pingletApi.user.api.UserCreationService;
import com.pinglet.pingletApi.user.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserCreationServiceImpl implements UserCreationService {

    private final UserService userService;

    @Override
    public CreatedUserView createUser(CreateUserCommand command) {

        User user = userService.createUser(
                command.username(),
                command.email(),
                command.password()
        );

        return new CreatedUserView(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.isEmailVerified(),
                user.isBanned()
        );
    }
}
