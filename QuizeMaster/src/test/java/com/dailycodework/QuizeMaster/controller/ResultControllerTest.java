package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.OptionReviewResponse;
import com.dailycodework.QuizeMaster.dto.QuestionReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultSummaryResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.service.ResultService;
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
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ResultControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ResultService resultService;

    @InjectMocks
    private ResultController resultController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(resultController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/student/results/{attemptId} - Retrieve Completed Result (200 OK)")
    void testGetStudentResult_Success() throws Exception {
        ResultSummaryResponse response = ResultSummaryResponse.builder()
                .attemptId(100L)
                .quizId(1L)
                .quizTitle("Spring Boot Security")
                .attemptNumber(1)
                .totalQuestions(10)
                .correctAnswers(8)
                .incorrectAnswers(2)
                .unanswered(0)
                .totalMarks(20)
                .obtainedMarks(16)
                .percentage(80.0)
                .passingPercentage(70.0)
                .passed(true)
                .status(AttemptStatus.COMPLETED)
                .timeTakenSeconds(600)
                .startedAt(LocalDateTime.now().minusMinutes(10))
                .completedAt(LocalDateTime.now())
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(resultService.getStudentResult("student@quizmaster.com", 100L))
                .thenReturn(response);

        mockMvc.perform(get("/api/student/results/{attemptId}", 100L)
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.attemptId").value(100))
                .andExpect(jsonPath("$.data.percentage").value(80.0))
                .andExpect(jsonPath("$.data.passed").value(true));

        verify(resultService, times(1)).getStudentResult("student@quizmaster.com", 100L);
    }

    @Test
    @DisplayName("GET /api/student/results/{attemptId}/review - Retrieve Question Breakdown (200 OK)")
    void testGetStudentReview_Success() throws Exception {
        ResultSummaryResponse summary = ResultSummaryResponse.builder()
                .attemptId(100L)
                .quizTitle("Spring Boot Security")
                .percentage(100.0)
                .passed(true)
                .build();

        OptionReviewResponse opt1 = OptionReviewResponse.builder().id(1L).optionText("JWT").isCorrect(true).build();
        OptionReviewResponse opt2 = OptionReviewResponse.builder().id(2L).optionText("Cookie").isCorrect(false).build();

        QuestionReviewResponse qReview = QuestionReviewResponse.builder()
                .questionId(10L)
                .questionText("Which token format is used?")
                .marks(5)
                .marksObtained(5)
                .isCorrect(true)
                .selectedOptionId(1L)
                .selectedOptionText("JWT")
                .correctOptionId(1L)
                .correctOptionText("JWT")
                .explanation("JWT is stateless and compact.")
                .options(List.of(opt1, opt2))
                .build();

        ResultReviewResponse reviewResponse = ResultReviewResponse.builder()
                .summary(summary)
                .questions(List.of(qReview))
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(resultService.getStudentReview("student@quizmaster.com", 100L))
                .thenReturn(reviewResponse);

        mockMvc.perform(get("/api/student/results/{attemptId}/review", 100L)
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.questions", hasSize(1)))
                .andExpect(jsonPath("$.data.questions[0].correctOptionText").value("JWT"))
                .andExpect(jsonPath("$.data.questions[0].explanation").value("JWT is stateless and compact."));
    }

    @Test
    @DisplayName("GET /api/student/results/{attemptId} - Not Found or Non-Owned Attempt (404 Not Found)")
    void testGetStudentResult_NotFound() throws Exception {
        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(resultService.getStudentResult("student@quizmaster.com", 999L))
                .thenThrow(new ResourceNotFoundException("QuizAttempt", "id", 999L));

        mockMvc.perform(get("/api/student/results/{attemptId}", 999L)
                        .principal(mockPrincipal))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
