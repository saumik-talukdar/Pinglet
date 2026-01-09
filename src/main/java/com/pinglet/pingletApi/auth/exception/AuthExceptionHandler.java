package com.pinglet.pingletApi.auth.exception;

import com.pinglet.pingletApi.common.api.ApiError;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {

    @ExceptionHandler(AuthException.class)
    public ResponseEntity<ApiError> handleAuthException(AuthException ex) {
        return ResponseEntity
                .status(mapStatus(ex))
                .body(new ApiError(ex.getCode(), ex.getMessage()));
    }

    private HttpStatus mapStatus(AuthException ex) {
        if (ex instanceof InvalidCredentialsException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (ex instanceof InvalidSessionException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (ex instanceof InvalidVerificationTokenException) {
            return HttpStatus.UNAUTHORIZED;
        }
        if (ex instanceof EmailNotVerifiedException) {
            return HttpStatus.FORBIDDEN;
        }
        if (ex instanceof UserBannedException) {
            return HttpStatus.FORBIDDEN;
        }
        if (ex instanceof AccessDeniedException) {
            return HttpStatus.FORBIDDEN;
        }

        return HttpStatus.BAD_REQUEST;
    }
}
