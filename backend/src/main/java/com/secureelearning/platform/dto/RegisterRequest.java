package com.secureelearning.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.Set;

public record RegisterRequest(
    @NotBlank String fullName,
    @NotBlank String username,
    @Email String email,
    @NotBlank String password,
    Set<String> roles
) {
}
