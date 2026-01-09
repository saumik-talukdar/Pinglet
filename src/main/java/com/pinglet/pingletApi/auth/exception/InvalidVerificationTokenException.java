package com.pinglet.pingletApi.auth.exception;

public class InvalidVerificationTokenException extends AuthException{
    public InvalidVerificationTokenException() {
        super("INVALID_VERIFICATION_TOKEN", "The email verification token is invalid");
    }
}
