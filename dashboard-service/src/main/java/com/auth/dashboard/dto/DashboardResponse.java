package com.auth.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class DashboardResponse {
    private String title;
    private String welcomeMessage;
    private String userId;
    private String role;
    private LocalDateTime timestamp;
    private List<String> permissions;
    private Map<String, Object> data;
}
