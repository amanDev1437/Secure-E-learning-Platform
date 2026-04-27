package com.secureelearning.platform.dto;

import java.time.LocalDateTime;

public record ExamResultResponse(
    Long resultId,
    String examTitle,
    int score,
    double percentage,
    boolean passed,
    int correctAnswers,
    int totalQuestions,
    LocalDateTime submittedAt
) {
}
