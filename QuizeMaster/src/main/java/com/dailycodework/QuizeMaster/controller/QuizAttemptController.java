package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.AttemptDetailResponse;
import com.dailycodework.QuizeMaster.dto.QuizResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartResponse;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.StudentAttemptSummaryResponse;
import com.dailycodework.QuizeMaster.service.QuizAttemptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/student/attempts")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Attempts", description = "Quiz attempt engine, real-time timer handling, and secure server-side scoring submission (Requires STUDENT role)")
@SecurityRequirement(name = "bearerAuth")
public class QuizAttemptController {

    private final QuizAttemptService quizAttemptService;

    @Operation(summary = "Start Quiz Attempt", description = "Initializes a server-authoritative attempt. Sets startedAt and expiresAt timestamps on the server, verifies max attempt limits, and returns sanitized questions.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Quiz attempt started"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Maximum attempts reached or active attempt already in progress"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found or not published")
    })
    @PostMapping("/start")
    public ResponseEntity<ApiResponse<QuizStartResponse>> startQuiz(
            @Parameter(hidden = true) Principal principal,
            @Valid @RequestBody QuizStartRequest request) {

        String email = principal != null ? principal.getName() : "";
        QuizStartResponse response = quizAttemptService.startQuiz(email, request);

        return new ResponseEntity<>(
                ApiResponse.success(response, "Quiz attempt started successfully"),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Get Attempt Details By ID", description = "Retrieves current attempt progress. Checks server time against expiresAt and transitions overdue attempts to TIME_EXPIRED automatically.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Attempt not found or belongs to another student")
    })
    @GetMapping("/{attemptId}")
    public ResponseEntity<ApiResponse<AttemptDetailResponse>> getAttemptById(
            @Parameter(hidden = true) Principal principal,
            @Parameter(description = "Attempt ID", required = true) @PathVariable Long attemptId) {

        String email = principal != null ? principal.getName() : "";
        AttemptDetailResponse response = quizAttemptService.getAttemptById(email, attemptId);

        return ResponseEntity.ok(ApiResponse.success(response, "Attempt retrieved successfully"));
    }

    @Operation(summary = "Get My Attempt History", description = "Retrieves all quiz attempts for the currently authenticated student.")
    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<StudentAttemptSummaryResponse>>> getMyAttempts(
            @Parameter(hidden = true) Principal principal) {

        String email = principal != null ? principal.getName() : "";
        List<StudentAttemptSummaryResponse> response = quizAttemptService.getStudentAttempts(email);

        return ResponseEntity.ok(ApiResponse.success(response, "My attempts retrieved successfully"));
    }

    @Operation(summary = "Submit Quiz Attempt", description = "Evaluates student answers against server database answer keys. Calculates marks, percentage, and pass/fail status. Transitions attempt to COMPLETED or TIME_EXPIRED.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz evaluated and scored successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Attempt is already completed or expired and cannot be resubmitted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Attempt not found or belongs to another student")
    })
    @PostMapping("/{attemptId}/submit")
    public ResponseEntity<ApiResponse<QuizResultResponse>> submitQuiz(
            @Parameter(hidden = true) Principal principal,
            @Parameter(description = "Attempt ID", required = true) @PathVariable Long attemptId,
            @Valid @RequestBody QuizSubmitRequest request) {

        String email = principal != null ? principal.getName() : "";
        QuizResultResponse response = quizAttemptService.submitQuiz(email, attemptId, request);

        return ResponseEntity.ok(ApiResponse.success(response, "Quiz submitted and evaluated successfully"));
    }
}
