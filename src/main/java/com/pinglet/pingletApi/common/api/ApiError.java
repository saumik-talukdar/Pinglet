package com.pinglet.pingletApi.common.api;

public record ApiError(
        String code,
        String message
) {}
