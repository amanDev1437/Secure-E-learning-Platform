package com.secureelearning.platform.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record UserSummaryResponse(
    Long id,
    String username,
    String fullName,
    String email,
    boolean enabled,
    Set<String> roles,
    LocalDateTime createdAt
) {
}
