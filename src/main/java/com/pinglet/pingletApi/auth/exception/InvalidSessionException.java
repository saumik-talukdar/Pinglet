package com.pinglet.pingletApi.auth.exception;

public class InvalidSessionException extends AuthException {
    public InvalidSessionException() {
        super("INVALID_SESSION", "Session expired or invalid");
    }
}

