package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionUpdateRequest;
import com.dailycodework.QuizeMaster.service.QuestionService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Questions", description = "Question and MCQ option management (Requires ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
public class QuestionController {

    private final QuestionService questionService;

    @Operation(summary = "Add Question to Quiz", description = "Adds a new multiple choice question to a quiz. Enforces that the question must have at least 2 options and exactly 1 correct option.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Question created and added to quiz"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid options (less than 2 options or not exactly 1 correct option)"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @PostMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<ApiResponse<QuestionResponse>> addQuestionToQuiz(
            @Parameter(description = "Quiz ID to add question to", required = true) @PathVariable Long quizId,
            @Valid @RequestBody QuestionCreateRequest request) {
        QuestionResponse response = questionService.addQuestionToQuiz(quizId, request);
        return new ResponseEntity<>(
                ApiResponse.success(response, "Question added to quiz successfully"),
                HttpStatus.CREATED
        );
    }

    @Operation(summary = "Get Questions for Quiz", description = "Retrieves all questions with options and explanations for a given quiz.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Questions retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Quiz not found")
    })
    @GetMapping("/quizzes/{quizId}/questions")
    public ResponseEntity<ApiResponse<List<QuestionResponse>>> getQuestionsByQuizId(
            @Parameter(description = "Quiz ID", required = true) @PathVariable Long quizId) {
        List<QuestionResponse> questions = questionService.getQuestionsByQuizId(quizId);
        return ResponseEntity.ok(ApiResponse.success(questions, "Questions retrieved successfully"));
    }

    @Operation(summary = "Get Question By ID", description = "Retrieves question details including options, correct flag, and explanation.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Question found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Question not found")
    })
    @GetMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<QuestionResponse>> getQuestionById(
            @Parameter(description = "Question ID", required = true) @PathVariable Long id) {
        QuestionResponse question = questionService.getQuestionById(id);
        return ResponseEntity.ok(ApiResponse.success(question, "Question retrieved successfully"));
    }

    @Operation(summary = "Update Question", description = "Updates question text, marks, explanation, difficulty, and MCQ options while enforcing exactly 1 correct option.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Question updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Validation error or invalid MCQ options"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Question not found")
    })
    @PutMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<QuestionResponse>> updateQuestion(
            @Parameter(description = "Question ID to update", required = true) @PathVariable Long id,
            @Valid @RequestBody QuestionUpdateRequest request) {
        QuestionResponse updatedQuestion = questionService.updateQuestion(id, request);
        return ResponseEntity.ok(ApiResponse.success(updatedQuestion, "Question updated successfully"));
    }

    @Operation(summary = "Delete Question", description = "Deletes a question and its associated options.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Question deleted"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Question not found")
    })
    @DeleteMapping("/questions/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteQuestion(
            @Parameter(description = "Question ID to delete", required = true) @PathVariable Long id) {
        questionService.deleteQuestion(id);
        return ResponseEntity.ok(ApiResponse.success("Question deleted successfully"));
    }
}
