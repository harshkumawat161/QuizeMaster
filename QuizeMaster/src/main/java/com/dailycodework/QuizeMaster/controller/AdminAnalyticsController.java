package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.AdminDashboardResponse;
import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.service.AdminAnalyticsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Analytics", description = "Platform KPIs, registration trends, attempt volumes, and popularity metrics (Requires ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
public class AdminAnalyticsController {

    private final AdminAnalyticsService adminAnalyticsService;

    @Operation(summary = "Get Admin Dashboard Overview", description = "Retrieves high-level platform statistics including active/inactive students, quiz status counts, pass percentages, and popular quizzes.")
    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminDashboard() {
        AdminDashboardResponse response = adminAnalyticsService.getAdminAnalytics();
        return ResponseEntity.ok(ApiResponse.success(response, "Admin dashboard retrieved successfully"));
    }

    @Operation(summary = "Get Admin Analytics & Trends", description = "Retrieves comprehensive analytics and chart-ready datasets (registration trends, attempt volume over time, score distributions).")
    @GetMapping("/analytics")
    public ResponseEntity<ApiResponse<AdminDashboardResponse>> getAdminAnalytics() {
        AdminDashboardResponse response = adminAnalyticsService.getAdminAnalytics();
        return ResponseEntity.ok(ApiResponse.success(response, "Admin analytics retrieved successfully"));
    }
}
