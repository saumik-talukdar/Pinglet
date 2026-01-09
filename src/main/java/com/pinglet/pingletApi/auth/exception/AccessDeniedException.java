package com.pinglet.pingletApi.auth.exception;

public class AccessDeniedException extends AuthException {
    public AccessDeniedException() {
        super("ACCESS_DENIED", "Access denied");
    }
}
