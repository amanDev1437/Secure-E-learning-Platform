package com.secureelearning.platform.dto;

import java.util.List;

public record ExamResponse(
    Long id,
    String title,
    int durationMinutes,
    int totalMarks,
    int passingMarks,
    boolean randomizedQuestions,
    List<QuestionView> questions
) {
    public record QuestionView(Long id, String questionText, String optionA, String optionB, String optionC, String optionD, int marks) {}
}
