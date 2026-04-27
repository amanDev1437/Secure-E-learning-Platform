package com.secureelearning.platform.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public record ExamSubmissionRequest(
    @NotNull Long examId,
    List<AnswerSubmission> answers
) {
    public record AnswerSubmission(Long questionId, String selectedOption) {}
}
