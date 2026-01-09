package com.pinglet.pingletApi.auth.exception;

public class UserBannedException extends AuthException {
    public UserBannedException() {
        super("USER_BANNED", "User account is banned");
    }
}

