package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizDetailResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.service.StudentQuizService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/student/quizzes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Discovery", description = "Quiz discovery and sanitized preview endpoints for authenticated students")
@SecurityRequirement(name = "bearerAuth")
public class StudentQuizController {

    private final StudentQuizService studentQuizService;

    @Operation(summary = "Discover Published Quizzes", description = "Lists published quizzes with remaining attempts for the logged-in student, supporting category, difficulty, duration filtering and search.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StudentQuizSummaryResponse>>> getPublishedQuizzes(
            @Parameter(hidden = true) Principal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) Integer maxDuration,
            @RequestParam(required = false) String search) {

        String email = principal != null ? principal.getName() : "";
        PageResponse<StudentQuizSummaryResponse> quizzes = studentQuizService.getPublishedQuizzes(
                email, page, size, sortBy, sortDir, categoryId, difficulty, maxDuration, search);

        return ResponseEntity.ok(ApiResponse.success(quizzes, "Published quizzes retrieved successfully"));
    }

    @Operation(summary = "Get Published Quiz Details", description = "Retrieves sanitized quiz details and question structure. Correct answers and explanations are strictly omitted.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz details retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found or not published")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentQuizDetailResponse>> getPublishedQuizById(
            @Parameter(description = "Quiz ID", required = true) @PathVariable Long id,
            @Parameter(hidden = true) Principal principal) {

        String email = principal != null ? principal.getName() : "";
        StudentQuizDetailResponse quizDetail = studentQuizService.getPublishedQuizById(email, id);

        return ResponseEntity.ok(ApiResponse.success(quizDetail, "Quiz details retrieved successfully"));
    }
}
