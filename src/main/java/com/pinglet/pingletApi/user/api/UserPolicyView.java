package com.pinglet.pingletApi.user.api;

public record UserPolicyView(
        boolean banned,
        boolean deleted,
        boolean emailVerified
) {}
