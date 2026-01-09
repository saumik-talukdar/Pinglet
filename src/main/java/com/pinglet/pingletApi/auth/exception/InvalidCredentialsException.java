package com.pinglet.pingletApi.auth.exception;


public class InvalidCredentialsException extends AuthException {
    public InvalidCredentialsException() {
        super("INVALID_CREDENTIALS", "Invalid username or password");
    }
}

