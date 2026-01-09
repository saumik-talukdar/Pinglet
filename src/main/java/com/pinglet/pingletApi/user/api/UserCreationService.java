package com.pinglet.pingletApi.user.api;

public interface UserCreationService {
    CreatedUserView createUser(CreateUserCommand user);
}
