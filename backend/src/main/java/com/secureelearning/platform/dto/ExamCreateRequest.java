package com.secureelearning.platform.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public record ExamCreateRequest(
    @NotBlank String title,
    @Min(1) int durationMinutes,
    @Min(1) int passingMarks,
    boolean randomizedQuestions,
    List<QuestionRequest> questions
) {
}
