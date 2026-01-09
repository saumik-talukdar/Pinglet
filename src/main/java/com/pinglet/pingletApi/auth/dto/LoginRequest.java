package com.pinglet.pingletApi.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank
    private String identifier; // username OR email

    @NotBlank
    private String password;

    @NotBlank
    private String deviceId;
}
