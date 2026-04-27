package com.secureelearning.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record QuestionRequest(
    @NotBlank String questionText,
    @NotBlank String optionA,
    @NotBlank String optionB,
    @NotBlank String optionC,
    @NotBlank String optionD,
    @NotBlank String correctOption,
    @Min(1) @Max(100) int marks
) {
}
