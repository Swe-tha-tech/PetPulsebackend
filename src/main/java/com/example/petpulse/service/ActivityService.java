package com.example.petpulse.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.petpulse.entity.ActivityLog;
import com.example.petpulse.repository.ActivityLogRepository;

@Service
public class ActivityService {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    public void logActivity(String description, String roleVisibility) {
        ActivityLog log = new ActivityLog(description, roleVisibility);
        activityLogRepository.save(log);
    }

    public List<ActivityLog> getRecentActivities(com.example.petpulse.entity.User user) {
        String role = user.getRole().name();
        if ("ROLE_ADMIN".equals(role)) {
            return activityLogRepository.findTop10ByOrderByCreatedAtDesc();
        } else {
            String prefix = user.getUsername() + " ";
            return activityLogRepository.findAll().stream()
                    .filter(log -> log.getActionDescription() != null && log.getActionDescription().startsWith(prefix))
                    .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                    .limit(10)
                    .toList();
        }
    }
}
