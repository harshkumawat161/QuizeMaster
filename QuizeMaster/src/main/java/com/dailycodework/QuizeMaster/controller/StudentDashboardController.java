package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.StudentDashboardResponse;
import com.dailycodework.QuizeMaster.service.StudentDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/student/dashboard")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Dashboard", description = "Student metrics, KPIs, and chart datasets (Requires STUDENT role)")
@SecurityRequirement(name = "bearerAuth")
public class StudentDashboardController {

    private final StudentDashboardService studentDashboardService;

    @Operation(summary = "Get Student Dashboard Summary", description = "Retrieves student summary metrics including total attempts, passes, fails, average score, recent attempts, score timeline, and category mastery.")
    @GetMapping
    public ResponseEntity<ApiResponse<StudentDashboardResponse>> getStudentDashboard(
            @Parameter(hidden = true) Principal principal) {
        String email = principal != null ? principal.getName() : "";
        StudentDashboardResponse response = studentDashboardService.getStudentDashboard(email);

        return ResponseEntity.ok(ApiResponse.success(response, "Student dashboard retrieved successfully"));
    }
}
