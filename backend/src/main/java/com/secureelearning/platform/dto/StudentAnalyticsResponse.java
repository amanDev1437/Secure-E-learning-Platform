package com.secureelearning.platform.dto;

import java.util.List;

public record StudentAnalyticsResponse(
    String studentName,
    long examsTaken,
    double averageScore,
    long enrolledCourses,
    List<ExamResultResponse> results
) {
}
