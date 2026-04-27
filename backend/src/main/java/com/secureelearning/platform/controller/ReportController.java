package com.secureelearning.platform.controller;

import com.secureelearning.platform.dto.StudentAnalyticsResponse;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.service.AuthService;
import com.secureelearning.platform.service.ReportService;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;
    private final AuthService authService;

    public ReportController(ReportService reportService, AuthService authService) {
        this.reportService = reportService;
        this.authService = authService;
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<StudentAnalyticsResponse> studentReport(Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(reportService.getStudentAnalytics(user));
    }
}
