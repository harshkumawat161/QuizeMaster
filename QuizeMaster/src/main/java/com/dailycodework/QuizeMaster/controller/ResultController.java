package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.ResultReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultSummaryResponse;
import com.dailycodework.QuizeMaster.service.ResultService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/student/results")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Results", description = "Completed quiz attempt results and detailed answer review (Requires STUDENT role)")
@SecurityRequirement(name = "bearerAuth")
public class ResultController {

    private final ResultService resultService;

    @Operation(summary = "Get Quiz Result Summary", description = "Retrieves score, percentage, pass/fail status, and duration for a completed attempt.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Result summary found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Attempt is still in progress"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Attempt not found or belongs to another student")
    })
    @GetMapping("/{attemptId}")
    public ResponseEntity<ApiResponse<ResultSummaryResponse>> getStudentResult(
            @Parameter(hidden = true) Principal principal,
            @Parameter(description = "Attempt ID", required = true) @PathVariable Long attemptId) {

        String email = principal != null ? principal.getName() : "";
        ResultSummaryResponse response = resultService.getStudentResult(email, attemptId);

        return ResponseEntity.ok(ApiResponse.success(response, "Quiz result retrieved successfully"));
    }

    @Operation(summary = "Get Detailed Answer Review", description = "Retrieves question-by-question review showing selected option, correct answer, correctness status, and explanations.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Detailed review retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Attempt is still in progress"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Attempt not found or belongs to another student")
    })
    @GetMapping("/{attemptId}/review")
    public ResponseEntity<ApiResponse<ResultReviewResponse>> getStudentReview(
            @Parameter(hidden = true) Principal principal,
            @Parameter(description = "Attempt ID", required = true) @PathVariable Long attemptId) {

        String email = principal != null ? principal.getName() : "";
        ResultReviewResponse response = resultService.getStudentReview(email, attemptId);

        return ResponseEntity.ok(ApiResponse.success(response, "Quiz review retrieved successfully"));
    }
}
