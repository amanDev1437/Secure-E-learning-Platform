package com.secureelearning.platform.controller;

import com.secureelearning.platform.dto.DashboardResponse;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.service.AuthService;
import com.secureelearning.platform.service.ReportService;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final AuthService authService;
    private final ReportService reportService;

    public DashboardController(AuthService authService, ReportService reportService) {
        this.authService = authService;
        this.reportService = reportService;
    }

    @GetMapping
    public ResponseEntity<DashboardResponse> dashboard(Principal principal) {
        User user = authService.getCurrentUser(principal.getName());
        String role = user.getRoles().stream().findFirst().map(roleItem -> roleItem.getName().name()).orElse("STUDENT");
        return ResponseEntity.ok(new DashboardResponse(
            role,
            reportService.buildDashboardSummary(user),
            reportService.recentActivity()
        ));
    }
}
