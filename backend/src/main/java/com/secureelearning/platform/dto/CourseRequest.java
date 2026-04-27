package com.secureelearning.platform.dto;

import jakarta.validation.constraints.NotBlank;

public record CourseRequest(
    @NotBlank String title,
    @NotBlank String description,
    @NotBlank String courseCode,
    boolean published
) {
}
