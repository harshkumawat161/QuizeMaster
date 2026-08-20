package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizResponse;
import com.dailycodework.QuizeMaster.dto.QuizUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.service.QuizService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/quizzes")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Quizzes", description = "Quiz authoring, configuration, and publishing lifecycle management (Requires ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
public class QuizController {

    private final QuizService quizService;

    @Operation(summary = "Create Quiz", description = "Creates a new draft quiz with duration, difficulty, and max attempt settings.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Quiz created in DRAFT status"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error on quiz parameters"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Specified Category ID not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Quiz title already exists")
    })
    @PostMapping
    public ResponseEntity<ApiResponse<QuizResponse>> createQuiz(
            @Valid @RequestBody QuizCreateRequest request) {
        QuizResponse response = quizService.createQuiz(request);
        return new ResponseEntity<>(
                ApiResponse.success(response, "Quiz created successfully"),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Get All Quizzes (Paginated & Filtered)", description = "Retrieves quizzes with filtering by category, difficulty, status, and title search.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<QuizResponse>>> getAllQuizzes(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) QuizStatus status,
            @RequestParam(required = false) String search) {
        PageResponse<QuizResponse> quizzes = quizService.getAllQuizzes(
                page, size, sortBy, sortDir, categoryId, difficulty, status, search);
        return ResponseEntity.ok(ApiResponse.success(quizzes, "Quizzes retrieved successfully"));
    }

    @Operation(summary = "Get Quiz By ID", description = "Retrieves full administrative quiz details including questions and options.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> getQuizById(
            @Parameter(description = "Quiz ID", required = true) @PathVariable Long id) {
        QuizResponse quiz = quizService.getQuizById(id);
        return ResponseEntity.ok(ApiResponse.success(quiz, "Quiz retrieved successfully"));
    }

    @Operation(summary = "Update Quiz", description = "Updates quiz settings, duration, passing percentage, or difficulty.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz or Category not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate quiz title")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<QuizResponse>> updateQuiz(
            @Parameter(description = "Quiz ID to update", required = true) @PathVariable Long id,
            @Valid @RequestBody QuizUpdateRequest request) {
        QuizResponse updatedQuiz = quizService.updateQuiz(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedQuiz, "Quiz updated successfully"));
    }

    @Operation(summary = "Delete Quiz", description = "Deletes a quiz and cascades removal of associated questions.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuiz(
            @Parameter(description = "Quiz ID to delete", required = true) @PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.ok(ApiResponse.success("Quiz deleted successfully"));
    }

    @Operation(summary = "Publish Quiz", description = "Publishes a quiz to make it discoverable to students. Enforces invariant that quiz must have at least 1 question.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz successfully published"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cannot publish quiz with zero questions"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @PatchMapping("/{id}/publish")
    public ResponseEntity<ApiResponse<QuizResponse>> publishQuiz(
            @Parameter(description = "Quiz ID to publish", required = true) @PathVariable Long id) {
        QuizResponse publishedQuiz = quizService.publishQuiz(id);
        return ResponseEntity.ok(ApiResponse.success(publishedQuiz, "Quiz published successfully"));
    }

    @Operation(summary = "Unpublish Quiz", description = "Unpublishes a quiz, hiding it from student discovery without deleting attempt records.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Quiz unpublished"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @PatchMapping("/{id}/unpublish")
    public ResponseEntity<ApiResponse<QuizResponse>> unpublishQuiz(
            @Parameter(description = "Quiz ID to unpublish", required = true) @PathVariable Long id) {
        QuizResponse unpublishedQuiz = quizService.unpublishQuiz(id);
        return ResponseEntity.ok(ApiResponse.success(unpublishedQuiz, "Quiz unpublished successfully"));
    }
}
