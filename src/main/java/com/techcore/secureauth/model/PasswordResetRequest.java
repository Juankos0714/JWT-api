package com.techcore.secureauth.model;

import jakarta.validation.constraints.NotBlank;

public record PasswordResetRequest(
        @NotBlank String token,
        @NotBlank String newPassword
) {}