package com.secureelearning.platform.dto;

import java.time.LocalDateTime;

public record ActivityLogResponse(
    Long id,
    String action,
    String description,
    String username,
    String ipAddress,
    LocalDateTime createdAt
) {
}
