package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.StudentOptionResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuestionResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizDetailResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.service.StudentQuizService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.security.Principal;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StudentQuizControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StudentQuizService studentQuizService;

    @InjectMocks
    private StudentQuizController studentQuizController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentQuizController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/student/quizzes - Returns Paginated Published Quizzes (200 OK)")
    void testGetPublishedQuizzes_Success() throws Exception {
        StudentQuizSummaryResponse summary = StudentQuizSummaryResponse.builder()
                .id(1L)
                .title("Java Core Fundamentals")
                .description("Test your Java skills")
                .categoryName("Java")
                .difficulty(Difficulty.EASY)
                .duration(20)
                .maxAttempts(3)
                .remainingAttempts(2)
                .totalQuestions(5)
                .totalMarks(10)
                .build();

        PageResponse<StudentQuizSummaryResponse> pageResponse = PageResponse.<StudentQuizSummaryResponse>builder()
                .content(List.of(summary))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .isLast(true)
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(studentQuizService.getPublishedQuizzes(
                eq("student@quizmaster.com"), eq(0), eq(10), eq("createdAt"), eq("desc"),
                isNull(), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/student/quizzes")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].title").value("Java Core Fundamentals"))
                .andExpect(jsonPath("$.data.content[0].remainingAttempts").value(2))
                .andExpect(jsonPath("$.data.content[0].isCorrect").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/student/quizzes/{id} - Get Quiz Details with Sanitized Options (200 OK)")
    void testGetPublishedQuizById_Success() throws Exception {
        StudentOptionResponse opt1 = StudentOptionResponse.builder().id(1L).optionText("Option A").build();
        StudentOptionResponse opt2 = StudentOptionResponse.builder().id(2L).optionText("Option B").build();

        StudentQuestionResponse q1 = StudentQuestionResponse.builder()
                .id(10L)
                .questionText("Sample Question?")
                .marks(2)
                .options(List.of(opt1, opt2))
                .build();

        StudentQuizDetailResponse detail = StudentQuizDetailResponse.builder()
                .id(1L)
                .title("Java Core Fundamentals")
                .duration(20)
                .remainingAttempts(3)
                .questions(List.of(q1))
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(studentQuizService.getPublishedQuizById(eq("student@quizmaster.com"), eq(1L)))
                .thenReturn(detail);

        mockMvc.perform(get("/api/student/quizzes/{id}", 1L)
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(1))
                .andExpect(jsonPath("$.data.questions[0].options[0].optionText").value("Option A"))
                .andExpect(jsonPath("$.data.questions[0].options[0].isCorrect").doesNotExist())
                .andExpect(jsonPath("$.data.questions[0].explanation").doesNotExist());
    }

    @Test
    @DisplayName("GET /api/student/quizzes/{id} - Unpublished or Not Found Returns 404 Not Found")
    void testGetPublishedQuizById_NotFound() throws Exception {
        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(studentQuizService.getPublishedQuizById(eq("student@quizmaster.com"), eq(999L)))
                .thenThrow(new ResourceNotFoundException("Quiz", "id", 999L));

        mockMvc.perform(get("/api/student/quizzes/{id}", 999L)
                        .principal(mockPrincipal))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
