package com.secureelearning.platform.controller;

import com.secureelearning.platform.dto.ActivityLogResponse;
import com.secureelearning.platform.dto.UserSummaryResponse;
import com.secureelearning.platform.service.ReportService;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final ReportService reportService;

    public AdminController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        return ResponseEntity.ok(Map.of(
            "users", reportService.users().size(),
            "activityEvents", reportService.activityLogs().size()
        ));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserSummaryResponse>> users() {
        return ResponseEntity.ok(reportService.users());
    }

    @GetMapping("/activity")
    public ResponseEntity<List<ActivityLogResponse>> activity() {
        return ResponseEntity.ok(reportService.activityLogs());
    }
}
