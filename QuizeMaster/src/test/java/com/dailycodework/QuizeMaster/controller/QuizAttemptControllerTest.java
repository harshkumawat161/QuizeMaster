package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.AttemptDetailResponse;
import com.dailycodework.QuizeMaster.dto.QuestionAnswerRequest;
import com.dailycodework.QuizeMaster.dto.QuizResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartResponse;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.StudentAttemptSummaryResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuestionResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.QuizAttemptService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

import java.security.Principal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class QuizAttemptControllerTest {

    private MockMvc mockMvc;

    @Mock
    private QuizAttemptService quizAttemptService;

    @InjectMocks
    private QuizAttemptController quizAttemptController;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(quizAttemptController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("POST /api/student/attempts/start - Start Quiz (201 Created)")
    void testStartQuiz_Success() throws Exception {
        QuizStartRequest request = QuizStartRequest.builder().quizId(1L).build();

        QuizStartResponse response = QuizStartResponse.builder()
                .attemptId(100L)
                .quizId(1L)
                .quizTitle("Java Basics")
                .attemptNumber(1)
                .durationMinutes(30)
                .startedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(30))
                .remainingTimeSeconds(1800L)
                .questions(List.of(StudentQuestionResponse.builder().id(10L).questionText("Q1").build()))
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(quizAttemptService.startQuiz(eq("student@quizmaster.com"), any(QuizStartRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/student/attempts/start")
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.attemptId").value(100))
                .andExpect(jsonPath("$.data.attemptNumber").value(1))
                .andExpect(jsonPath("$.data.questions", hasSize(1)));

        verify(quizAttemptService, times(1))
                .startQuiz(eq("student@quizmaster.com"), any(QuizStartRequest.class));
    }

    @Test
    @DisplayName("POST /api/student/attempts/start - Max Attempts Exceeded (400 Bad Request)")
    void testStartQuiz_MaxAttemptsExceeded() throws Exception {
        QuizStartRequest request = QuizStartRequest.builder().quizId(1L).build();
        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(quizAttemptService.startQuiz(eq("student@quizmaster.com"), any(QuizStartRequest.class)))
                .thenThrow(new BadRequestException("You have reached the maximum allowed attempts (3) for this quiz."));

        mockMvc.perform(post("/api/student/attempts/start")
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("maximum allowed attempts")));
    }

    @Test
    @DisplayName("GET /api/student/attempts/{attemptId} - Get Attempt Details (200 OK)")
    void testGetAttemptById_Success() throws Exception {
        AttemptDetailResponse response = AttemptDetailResponse.builder()
                .attemptId(100L)
                .quizId(1L)
                .quizTitle("Java Basics")
                .status(AttemptStatus.IN_PROGRESS)
                .startedAt(LocalDateTime.now())
                .expiresAt(LocalDateTime.now().plusMinutes(20))
                .remainingTimeSeconds(1200L)
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(quizAttemptService.getAttemptById("student@quizmaster.com", 100L))
                .thenReturn(response);

        mockMvc.perform(get("/api/student/attempts/{attemptId}", 100L)
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.attemptId").value(100))
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));
    }

    @Test
    @DisplayName("GET /api/student/attempts/my - Get My Attempts History (200 OK)")
    void testGetMyAttempts_Success() throws Exception {
        StudentAttemptSummaryResponse summary = StudentAttemptSummaryResponse.builder()
                .attemptId(100L)
                .quizId(1L)
                .quizTitle("Java Basics")
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(18)
                .totalMarks(20)
                .percentage(90.0)
                .passed(true)
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(quizAttemptService.getStudentAttempts("student@quizmaster.com"))
                .thenReturn(List.of(summary));

        mockMvc.perform(get("/api/student/attempts/my")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].score").value(18))
                .andExpect(jsonPath("$.data[0].passed").value(true));
    }

    @Test
    @DisplayName("POST /api/student/attempts/{attemptId}/submit - Submit Quiz and Score (200 OK)")
    void testSubmitQuiz_Success() throws Exception {
        QuizSubmitRequest request = QuizSubmitRequest.builder()
                .answers(List.of(QuestionAnswerRequest.builder().questionId(1L).selectedOptionId(2L).build()))
                .build();

        QuizResultResponse result = QuizResultResponse.builder()
                .attemptId(100L)
                .quizId(1L)
                .quizTitle("Java Basics")
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(10)
                .totalMarks(10)
                .percentage(100.0)
                .passed(true)
                .correctAnswers(1)
                .incorrectAnswers(0)
                .unanswered(0)
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(quizAttemptService.submitQuiz(eq("student@quizmaster.com"), eq(100L), any(QuizSubmitRequest.class)))
                .thenReturn(result);

        mockMvc.perform(post("/api/student/attempts/{attemptId}/submit", 100L)
                        .principal(mockPrincipal)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("Quiz submitted and evaluated successfully"))
                .andExpect(jsonPath("$.data.score").value(10))
                .andExpect(jsonPath("$.data.percentage").value(100.0))
                .andExpect(jsonPath("$.data.passed").value(true));
    }
}
