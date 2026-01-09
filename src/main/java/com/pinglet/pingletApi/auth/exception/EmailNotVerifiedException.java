package com.pinglet.pingletApi.auth.exception;

public class EmailNotVerifiedException extends AuthException {
    public EmailNotVerifiedException() {
        super("EMAIL_NOT_VERIFIED", "Email is not verified");
    }
}

