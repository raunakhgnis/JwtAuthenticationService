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
@RequestMapping("/faculty")
public class FacultyDashboardController {

    @GetMapping("/dashboard")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<DashboardResponse> getDashboard(@AuthenticationPrincipal Jwt jwt) {
        DashboardResponse response = DashboardResponse.builder()
                .title("Faculty Dashboard")
                .welcomeMessage("Welcome FACULTY – Teaching Dashboard")
                .userId(jwt.getSubject())
                .role("FACULTY")
                .timestamp(LocalDateTime.now())
                .permissions(List.of(
                        "MANAGE_COURSES",
                        "GRADE_ASSIGNMENTS",
                        "VIEW_STUDENT_RECORDS",
                        "CREATE_ANNOUNCEMENTS",
                        "SCHEDULE_CLASSES"
                ))
                .data(Map.of(
                        "coursesTeaching", List.of(
                                Map.of("code", "CS101", "name", "Introduction to Programming", "students", 45),
                                Map.of("code", "CS301", "name", "Data Structures", "students", 38),
                                Map.of("code", "CS401", "name", "Software Engineering", "students", 32)
                        ),
                        "pendingGrading", 23,
                        "upcomingClasses", List.of(
                                Map.of("course", "CS101", "time", "9:00 AM", "room", "Room 205"),
                                Map.of("course", "CS301", "time", "2:00 PM", "room", "Lab 3")
                        ),
                        "officeHours", "MWF 3:00 PM - 5:00 PM",
                        "researchProjects", 3,
                        "publications", 12,
                        "studentMeetings", 5
                ))
                .build();
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/courses")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Map<String, Object>> getCourses(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "currentSemester", "Spring 2025",
                "courses", List.of(
                        Map.of("code", "CS101", "name", "Introduction to Programming", "students", 45, "schedule", "MWF 9:00 AM"),
                        Map.of("code", "CS301", "name", "Data Structures", "students", 38, "schedule", "TTh 2:00 PM"),
                        Map.of("code", "CS401", "name", "Software Engineering", "students", 32, "schedule", "MWF 11:00 AM")
                )
        ));
    }

    @GetMapping("/students")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Map<String, Object>> getStudents(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "totalStudents", 115,
                "advisees", 12,
                "topPerformers", List.of(
                        Map.of("name", "Alice Johnson", "gpa", 4.0, "course", "CS101"),
                        Map.of("name", "Bob Smith", "gpa", 3.95, "course", "CS301")
                )
        ));
    }

    @GetMapping("/grading")
    @PreAuthorize("hasRole('FACULTY')")
    public ResponseEntity<Map<String, Object>> getGradingQueue(@AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(Map.of(
                "pendingAssignments", List.of(
                        Map.of("course", "CS101", "assignment", "Lab 5", "submissions", 42),
                        Map.of("course", "CS301", "assignment", "Project 2", "submissions", 35)
                ),
                "recentlyGraded", 67,
                "averageGradingTime", "2.5 days"
        ));
    }
}
