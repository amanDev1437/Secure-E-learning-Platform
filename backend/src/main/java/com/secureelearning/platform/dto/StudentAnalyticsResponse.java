package com.secureelearning.platform.dto;

import java.util.List;

public record StudentAnalyticsResponse(
    String studentName,
    long examsTaken,
    double averageScore,
    long coursesPublished,
    List<ExamResultResponse> results
) {
}
