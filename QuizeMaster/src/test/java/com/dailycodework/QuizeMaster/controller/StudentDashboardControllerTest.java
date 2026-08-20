package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.CategoryPerformanceSummary;
import com.dailycodework.QuizeMaster.dto.RecentAttemptSummary;
import com.dailycodework.QuizeMaster.dto.ScoreOverTimePoint;
import com.dailycodework.QuizeMaster.dto.StudentDashboardResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.StudentDashboardService;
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

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class StudentDashboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StudentDashboardService studentDashboardService;

    @InjectMocks
    private StudentDashboardController studentDashboardController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentDashboardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/student/dashboard - Retrieve Student Analytics (200 OK)")
    void testGetStudentDashboard_Success() throws Exception {
        RecentAttemptSummary attemptSummary = RecentAttemptSummary.builder()
                .attemptId(1L)
                .quizId(10L)
                .quizTitle("Java Basics")
                .percentage(85.0)
                .passed(true)
                .status(AttemptStatus.COMPLETED)
                .attemptedAt(LocalDateTime.now())
                .build();

        ScoreOverTimePoint scorePoint = ScoreOverTimePoint.builder()
                .attemptId(1L)
                .quizTitle("Java Basics")
                .date(LocalDateTime.now())
                .percentage(85.0)
                .score(17)
                .build();

        CategoryPerformanceSummary catSummary = CategoryPerformanceSummary.builder()
                .categoryId(1L)
                .categoryName("Java")
                .quizzesAttempted(1)
                .quizzesPassed(1)
                .averagePercentage(85.0)
                .build();

        StudentDashboardResponse response = StudentDashboardResponse.builder()
                .totalQuizzesAttempted(1)
                .totalPassed(1)
                .totalFailed(0)
                .averageScore(85.0)
                .highestScore(85.0)
                .totalQuestionsAnswered(10)
                .recentAttempts(List.of(attemptSummary))
                .scoreOverTime(List.of(scorePoint))
                .categoryPerformance(List.of(catSummary))
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(studentDashboardService.getStudentDashboard("student@quizmaster.com"))
                .thenReturn(response);

        mockMvc.perform(get("/api/student/dashboard")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalQuizzesAttempted").value(1))
                .andExpect(jsonPath("$.data.totalPassed").value(1))
                .andExpect(jsonPath("$.data.averageScore").value(85.0))
                .andExpect(jsonPath("$.data.recentAttempts", hasSize(1)))
                .andExpect(jsonPath("$.data.scoreOverTime", hasSize(1)))
                .andExpect(jsonPath("$.data.categoryPerformance", hasSize(1)));

        verify(studentDashboardService, times(1)).getStudentDashboard("student@quizmaster.com");
    }
}
