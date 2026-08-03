package com.secureelearning.platform.service;

import com.secureelearning.platform.entity.ActivityLog;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.repository.ActivityLogRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    public void log(User user, String action, String description, String ipAddress) {
        ActivityLog activityLog = new ActivityLog();
        activityLog.setUser(user);
        activityLog.setAction(action);
        activityLog.setDescription(description);
        activityLog.setIpAddress(ipAddress);
        activityLogRepository.save(activityLog);
    }

    public List<ActivityLog> recentActivity() {
        return activityLogRepository.findTop20ByOrderByCreatedAtDesc();
    }

    public List<ActivityLog> allActivity() {
        return activityLogRepository.findAllByOrderByCreatedAtDesc();
    }
}
