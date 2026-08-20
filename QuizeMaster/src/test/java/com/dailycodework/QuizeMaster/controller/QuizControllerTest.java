package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizResponse;
import com.dailycodework.QuizeMaster.dto.QuizUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.service.QuizService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class QuizControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuizService quizService;

    @InjectMocks
    private QuizController quizController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(quizController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/admin/quizzes - Successful Create (201 Created)")
    void testCreateQuiz_Success() throws Exception {
        QuizCreateRequest request = QuizCreateRequest.builder()
                .title("Java Fundamentals")
                .description("Basics of Java")
                .categoryId(1L)
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .build();

        QuizResponse response = QuizResponse.builder()
                .id(1L)
                .title("Java Fundamentals")
                .description("Basics of Java")
                .categoryId(1L)
                .categoryName("Java")
                .difficulty(Difficulty.EASY)
                .duration(30)
                .passingPercentage(70.0)
                .maxAttempts(3)
                .status(QuizStatus.DRAFT)
                .totalQuestions(0)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        when(quizService.createQuiz(any(QuizCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/quizzes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quiz created successfully"))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("Java Fundamentals"))
                .andExpect(jsonPath("$.data.status").value("DRAFT"));

        verify(quizService, times(1)).createQuiz(any(QuizCreateRequest.class));
    }

    @Test
    @DisplayName("POST /api/admin/quizzes - Validation Error for Invalid Fields (400 Bad Request)")
    void testCreateQuiz_ValidationError() throws Exception {
        QuizCreateRequest invalidRequest = QuizCreateRequest.builder()
                .title("") // Blank
                .duration(0) // Must be > 0
                .passingPercentage(150.0) // Must be <= 100
                .maxAttempts(0) // Must be >= 1
                .build();

        mockMvc.perform(post("/api/admin/quizzes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.title").exists())
                .andExpect(jsonPath("$.validationErrors.categoryId").exists())
                .andExpect(jsonPath("$.validationErrors.difficulty").exists())
                .andExpect(jsonPath("$.validationErrors.duration").exists())
                .andExpect(jsonPath("$.validationErrors.passingPercentage").exists())
                .andExpect(jsonPath("$.validationErrors.maxAttempts").exists());
    }

    @Test
    @DisplayName("GET /api/admin/quizzes/{id} - Successful Get by ID (200 OK)")
    void testGetQuizById_Success() throws Exception {
        QuizResponse response = QuizResponse.builder()
                .id(1L)
                .title("Spring Boot Quiz")
                .status(QuizStatus.DRAFT)
                .build();

        when(quizService.getQuizById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/admin/quizzes/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.title").value("Spring Boot Quiz"));
    }

    @Test
    @DisplayName("GET /api/admin/quizzes/{id} - Not Found (404 Not Found)")
    void testGetQuizById_NotFound() throws Exception {
        when(quizService.getQuizById(999L))
                .thenThrow(new ResourceNotFoundException("Quiz", "id", 999L));

        mockMvc.perform(get("/api/admin/quizzes/{id}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message", containsString("Quiz not found")));
    }

    @Test
    @DisplayName("PUT /api/admin/quizzes/{id} - Successful Update (200 OK)")
    void testUpdateQuiz_Success() throws Exception {
        QuizUpdateRequest updateRequest = QuizUpdateRequest.builder()
                .title("Updated Spring Boot Quiz")
                .description("Advanced topics")
                .categoryId(2L)
                .difficulty(Difficulty.HARD)
                .duration(60)
                .passingPercentage(80.0)
                .maxAttempts(2)
                .build();

        QuizResponse updatedResponse = QuizResponse.builder()
                .id(1L)
                .title("Updated Spring Boot Quiz")
                .difficulty(Difficulty.HARD)
                .duration(60)
                .passingPercentage(80.0)
                .maxAttempts(2)
                .build();

        when(quizService.updateQuiz(eq(1L), any(QuizUpdateRequest.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/admin/quizzes/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.title").value("Updated Spring Boot Quiz"))
                .andExpect(jsonPath("$.data.difficulty").value("HARD"));
    }

    @Test
    @DisplayName("DELETE /api/admin/quizzes/{id} - Successful Delete (200 OK)")
    void testDeleteQuiz_Success() throws Exception {
        doNothing().when(quizService).deleteQuiz(1L);

        mockMvc.perform(delete("/api/admin/quizzes/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quiz deleted successfully"));

        verify(quizService, times(1)).deleteQuiz(1L);
    }

    @Test
    @DisplayName("PATCH /api/admin/quizzes/{id}/publish - Publish Quiz with Questions (200 OK)")
    void testPublishQuiz_Success() throws Exception {
        QuizResponse publishedResponse = QuizResponse.builder()
                .id(1L)
                .title("Ready Quiz")
                .status(QuizStatus.PUBLISHED)
                .totalQuestions(5)
                .build();

        when(quizService.publishQuiz(1L)).thenReturn(publishedResponse);

        mockMvc.perform(patch("/api/admin/quizzes/{id}/publish", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));

        verify(quizService, times(1)).publishQuiz(1L);
    }

    @Test
    @DisplayName("PATCH /api/admin/quizzes/{id}/publish - Publish Quiz without Questions Returns 400 Bad Request")
    void testPublishQuiz_ZeroQuestions() throws Exception {
        when(quizService.publishQuiz(1L))
                .thenThrow(new BadRequestException("Cannot publish quiz with ID 1 because it contains zero questions."));

        mockMvc.perform(patch("/api/admin/quizzes/{id}/publish", 1L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("zero questions")));
    }

    @Test
    @DisplayName("PATCH /api/admin/quizzes/{id}/unpublish - Unpublish Quiz (200 OK)")
    void testUnpublishQuiz_Success() throws Exception {
        QuizResponse unpublishedResponse = QuizResponse.builder()
                .id(1L)
                .title("Published Quiz")
                .status(QuizStatus.UNPUBLISHED)
                .build();

        when(quizService.unpublishQuiz(1L)).thenReturn(unpublishedResponse);

        mockMvc.perform(patch("/api/admin/quizzes/{id}/unpublish", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UNPUBLISHED"));

        verify(quizService, times(1)).unpublishQuiz(1L);
    }

    @Test
    @DisplayName("GET /api/admin/quizzes - Get All Quizzes with Filter and Search (200 OK)")
    void testGetAllQuizzes_FilteringAndSearch() throws Exception {
        QuizResponse quiz1 = QuizResponse.builder().id(1L).title("Java Basics").difficulty(Difficulty.EASY).build();
        PageResponse<QuizResponse> pageResponse = PageResponse.<QuizResponse>builder()
                .content(List.of(quiz1))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .isFirst(true)
                .isLast(true)
                .build();

        when(quizService.getAllQuizzes(0, 10, "id", "asc", 1L, Difficulty.EASY, QuizStatus.DRAFT, "Java"))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/admin/quizzes")
                        .param("page", "0")
                        .param("size", "10")
                        .param("sortBy", "id")
                        .param("sortDir", "asc")
                        .param("categoryId", "1")
                        .param("difficulty", "EASY")
                        .param("status", "DRAFT")
                        .param("search", "Java"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].title").value("Java Basics"));
    }
}
