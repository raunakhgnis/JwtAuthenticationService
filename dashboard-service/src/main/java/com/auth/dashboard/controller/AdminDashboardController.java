package com.auth.dashboard.controller;

import com.auth.dashboard.dto.DashboardResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminDashboardController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal Jwt jwt) {
        DashboardResponse response = DashboardResponse.builder()
                .title("Admin Dashboard")
                .welcomeMessage("Welcome ADMIN – System Control Panel")
                .userId(jwt.getSubject())
                .role("ADMIN")
                .timestamp(LocalDateTime.now())
                .permissions(List.of(
                        "MANAGE_USERS",
                        "VIEW_ALL_REPORTS",
                        "SYSTEM_CONFIGURATION",
                        "AUDIT_LOGS",
                        "SECURITY_SETTINGS"
                ))
                .data(Map.of(
                        "totalUsers", 1250,
                        "activeStudents", 980,
                        "activeFaculty", 85,
                        "systemHealth", "HEALTHY",
                        "pendingApprovals", 12,
                        "recentAlerts", List.of(
                                "New user registration spike detected",
                                "System backup completed successfully",
                                "Security scan passed"
                        )
                ))
                .build();
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUsers(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "users", List.of(
                        Map.of("id", "user-001", "email", "admin@app.com", "role", "ADMIN"),
                        Map.of("id", "user-002", "email", "student@app.com", "role", "STUDENT"),
                        Map.of("id", "user-003", "email", "faculty@app.com", "role", "FACULTY")
                ),
                "total", 3
        ));
    }

    @GetMapping("/system-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        return ResponseEntity.ok(Map.of(
                "cpuUsage", "23%",
                "memoryUsage", "67%",
                "diskUsage", "45%",
                "uptime", "99.9%",
                "activeConnections", 156
        ));
    }
}
