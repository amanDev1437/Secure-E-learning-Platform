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
    LocalDateTime submittedAt,
    java.util.List<AnswerFeedback> feedback
) {
    public record AnswerFeedback(
        Long questionId,
        String questionText,
        String selectedOption,
        String selectedAnswer,
        String correctOption,
        String correctAnswer,
        boolean correct,
        int marks
    ) {}
}
