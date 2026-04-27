package com.secureelearning.platform.dto;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
    String role,
    Map<String, Object> stats,
    List<Map<String, Object>> recentActivity
) {
}
