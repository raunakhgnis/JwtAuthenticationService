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
@RequestMapping("/student")
public class StudentDashboardController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal Jwt jwt) {
        DashboardResponse response = DashboardResponse.builder()
                .title("Student Dashboard")
                .welcomeMessage("Welcome STUDENT – Course Overview")
                .userId(jwt.getSubject())
                .role("STUDENT")
                .timestamp(LocalDateTime.now())
                .permissions(List.of(
                        "VIEW_COURSES",
                        "SUBMIT_ASSIGNMENTS",
                        "VIEW_GRADES",
                        "ACCESS_LIBRARY",
                        "JOIN_DISCUSSIONS"
                ))
                .data(Map.of(
                        "enrolledCourses", List.of(
                                Map.of("code", "CS101", "name", "Introduction to Programming", "grade", "A"),
                                Map.of("code", "MATH201", "name", "Calculus II", "grade", "B+"),
                                Map.of("code", "ENG102", "name", "Technical Writing", "grade", "A-")
                        ),
                        "upcomingDeadlines", List.of(
                                Map.of("course", "CS101", "assignment", "Lab 5", "due", "2025-01-05"),
                                Map.of("course", "MATH201", "assignment", "Problem Set 8", "due", "2025-01-07")
                        ),
                        "gpa", 3.67,
                        "creditsCompleted", 45,
                        "creditsRemaining", 75,
                        "notifications", 3
                ))
                .build();
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/courses")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getCourses(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "currentSemester", "Spring 2025",
                "courses", List.of(
                        Map.of("code", "CS101", "name", "Introduction to Programming", "instructor", "Dr. Smith", "schedule", "MWF 9:00 AM"),
                        Map.of("code", "MATH201", "name", "Calculus II", "instructor", "Prof. Johnson", "schedule", "TTh 10:30 AM"),
                        Map.of("code", "ENG102", "name", "Technical Writing", "instructor", "Dr. Williams", "schedule", "MWF 2:00 PM")
                )
        ));
    }

    @GetMapping("/grades")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Map<String, Object>> getGrades(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "cumulativeGPA", 3.67,
                "semesterGPA", 3.75,
                "gradeHistory", List.of(
                        Map.of("semester", "Fall 2024", "gpa", 3.5),
                        Map.of("semester", "Spring 2024", "gpa", 3.8)
                )
        ));
    }
}
