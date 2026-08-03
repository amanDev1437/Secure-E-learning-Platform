package com.secureelearning.platform.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CourseResponse(
    Long id,
    String title,
    String description,
    String courseCode,
    String instructorName,
    boolean published,
    List<MaterialResponse> materials,
    List<ExamSummary> exams,
    long enrolledStudents,
    boolean enrolled,
    LocalDateTime createdAt
) {
    public record MaterialResponse(Long id, String title, String type, String filePath, String originalFileName) {}
    public record ExamSummary(Long id, String title, int durationMinutes, int totalMarks) {}
}
