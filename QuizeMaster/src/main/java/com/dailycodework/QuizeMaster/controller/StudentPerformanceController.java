package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.StudentPerformanceAnalyticsResponse;
import com.dailycodework.QuizeMaster.service.StudentPerformanceService;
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
@RequestMapping("/api/student/performance")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Performance", description = "In-depth performance analytics, category breakdown, and score progress timeline (Requires STUDENT role)")
@SecurityRequirement(name = "bearerAuth")
public class StudentPerformanceController {

    private final StudentPerformanceService studentPerformanceService;

    @Operation(summary = "Get Student Performance Analytics", description = "Calculates student deep analytics including highest, lowest, average percentages, category mastery breakdown, and historical trend points.")
    @GetMapping
    public ResponseEntity<ApiResponse<StudentPerformanceAnalyticsResponse>> getStudentPerformance(
            @Parameter(hidden = true) Principal principal) {
        String email = principal != null ? principal.getName() : "";
        StudentPerformanceAnalyticsResponse response = studentPerformanceService.getStudentPerformance(email);

        return ResponseEntity.ok(ApiResponse.success(response, "Student performance analytics retrieved successfully"));
    }
}
