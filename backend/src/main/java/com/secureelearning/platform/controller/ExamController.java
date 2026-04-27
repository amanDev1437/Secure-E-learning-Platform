package com.secureelearning.platform.controller;

import com.secureelearning.platform.dto.ExamCreateRequest;
import com.secureelearning.platform.dto.ExamResponse;
import com.secureelearning.platform.dto.ExamResultResponse;
import com.secureelearning.platform.dto.ExamSubmissionRequest;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.service.AuthService;
import com.secureelearning.platform.service.ExamService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;
    private final AuthService authService;

    public ExamController(ExamService examService, AuthService authService) {
        this.examService = examService;
        this.authService = authService;
    }

    @PostMapping("/course/{courseId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public ResponseEntity<ExamResponse> createExam(
        @PathVariable Long courseId,
        @Valid @RequestBody ExamCreateRequest request,
        Principal principal,
        HttpServletRequest httpRequest
    ) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(examService.createExam(courseId, request, user, httpRequest));
    }

    @GetMapping("/{examId}")
    public ResponseEntity<ExamResponse> getExam(@PathVariable Long examId) {
        return ResponseEntity.ok(examService.getExam(examId, false));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ExamResultResponse> submitExam(
        @Valid @RequestBody ExamSubmissionRequest request,
        Principal principal,
        HttpServletRequest httpRequest
    ) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(examService.submitExam(request, user, httpRequest));
    }

    @GetMapping("/my-results")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<ExamResultResponse>> myResults(Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        return ResponseEntity.ok(examService.resultsForStudent(user));
    }
}
