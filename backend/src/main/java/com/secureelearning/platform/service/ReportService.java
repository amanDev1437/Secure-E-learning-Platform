package com.secureelearning.platform.service;

import com.secureelearning.platform.dto.ExamResultResponse;
import com.secureelearning.platform.dto.ActivityLogResponse;
import com.secureelearning.platform.dto.StudentAnalyticsResponse;
import com.secureelearning.platform.dto.UserSummaryResponse;
import com.secureelearning.platform.entity.ActivityLog;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.RoleName;
import com.secureelearning.platform.repository.CourseRepository;
import com.secureelearning.platform.repository.EnrollmentRepository;
import com.secureelearning.platform.repository.ExamResultRepository;
import com.secureelearning.platform.repository.UserRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class ReportService {

    private final ExamService examService;
    private final ExamResultRepository examResultRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final ActivityLogService activityLogService;

    public ReportService(
        ExamService examService,
        ExamResultRepository examResultRepository,
        UserRepository userRepository,
        CourseRepository courseRepository,
        EnrollmentRepository enrollmentRepository,
        ActivityLogService activityLogService
    ) {
        this.examService = examService;
        this.examResultRepository = examResultRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.activityLogService = activityLogService;
    }

    public StudentAnalyticsResponse getStudentAnalytics(User student) {
        List<ExamResultResponse> results = examService.resultsForStudent(student);
        double averageScore = results.stream().mapToDouble(ExamResultResponse::percentage).average().orElse(0.0);
        return new StudentAnalyticsResponse(
            student.getFullName(),
            examResultRepository.countByStudent(student),
            Math.round(averageScore * 100.0) / 100.0,
            enrollmentRepository.countByStudent(student),
            results
        );
    }

    public Map<String, Object> buildDashboardSummary(User user) {
        Map<String, Object> stats = new HashMap<>();
        if (user.getRoles().stream().anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN)) {
            stats.put("users", userRepository.count());
            stats.put("students", userRepository.countByRoles_Name(RoleName.ROLE_STUDENT));
            stats.put("publishedCourses", courseRepository.countByPublishedTrue());
            stats.put("enrollments", enrollmentRepository.count());
        } else if (user.getRoles().stream().anyMatch(role -> role.getName() == RoleName.ROLE_INSTRUCTOR)) {
            stats.put("publishedCourses", courseRepository.countByPublishedTrue());
            stats.put("students", userRepository.countByRoles_Name(RoleName.ROLE_STUDENT));
        } else {
            stats.put("examsTaken", examResultRepository.countByStudent(user));
            stats.put("enrolledCourses", enrollmentRepository.countByStudent(user));
        }
        return stats;
    }

    public List<Map<String, Object>> recentActivity() {
        return activityLogService.recentActivity().stream().map(this::mapActivity).toList();
    }

    public List<UserSummaryResponse> users() {
        return userRepository.findAll().stream()
            .map(user -> new UserSummaryResponse(
                user.getId(),
                user.getUsername(),
                user.getFullName(),
                user.getEmail(),
                user.isEnabled(),
                user.getRoles().stream().map(role -> role.getName().name()).collect(java.util.stream.Collectors.toSet()),
                user.getCreatedAt()
            ))
            .toList();
    }

    public List<ActivityLogResponse> activityLogs() {
        return activityLogService.allActivity().stream()
            .map(log -> new ActivityLogResponse(
                log.getId(),
                log.getAction(),
                log.getDescription(),
                log.getUser() == null ? "System" : log.getUser().getUsername(),
                log.getIpAddress(),
                log.getCreatedAt()
            ))
            .toList();
    }

    private Map<String, Object> mapActivity(ActivityLog log) {
        return Map.of(
            "action", log.getAction(),
            "description", log.getDescription(),
            "createdAt", log.getCreatedAt(),
            "user", log.getUser() == null ? "System" : log.getUser().getUsername()
        );
    }
}
