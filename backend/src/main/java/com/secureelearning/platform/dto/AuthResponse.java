package com.secureelearning.platform.dto;

import java.util.Set;

public record AuthResponse(
    String token,
    Long userId,
    String username,
    String fullName,
    Set<String> roles
) {
}
