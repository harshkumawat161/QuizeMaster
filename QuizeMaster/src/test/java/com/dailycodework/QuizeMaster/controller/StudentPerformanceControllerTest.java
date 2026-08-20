package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.CategoryPerformanceMetric;
import com.dailycodework.QuizeMaster.dto.PerformanceTimelinePoint;
import com.dailycodework.QuizeMaster.dto.StudentPerformanceAnalyticsResponse;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.StudentPerformanceService;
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
class StudentPerformanceControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StudentPerformanceService studentPerformanceService;

    @InjectMocks
    private StudentPerformanceController studentPerformanceController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(studentPerformanceController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/student/performance - Retrieve Performance Analytics (200 OK)")
    void testGetStudentPerformance_Success() throws Exception {
        PerformanceTimelinePoint timelinePoint = PerformanceTimelinePoint.builder()
                .attemptId(1L)
                .quizTitle("JavaScript Fundamentals")
                .date(LocalDateTime.now())
                .score(18)
                .totalMarks(20)
                .percentage(90.0)
                .passed(true)
                .build();

        CategoryPerformanceMetric categoryMetric = CategoryPerformanceMetric.builder()
                .categoryId(1L)
                .categoryName("JavaScript")
                .averagePercentage(90.0)
                .highestPercentage(90.0)
                .quizzesAttempted(1)
                .quizzesPassed(1)
                .build();

        StudentPerformanceAnalyticsResponse response = StudentPerformanceAnalyticsResponse.builder()
                .totalAttempts(1)
                .passedAttempts(1)
                .failedAttempts(0)
                .averageScore(18.0)
                .highestScore(18.0)
                .lowestScore(18.0)
                .averagePercentage(90.0)
                .categoryPerformance(List.of(categoryMetric))
                .performanceOverTime(List.of(timelinePoint))
                .build();

        Principal mockPrincipal = () -> "student@quizmaster.com";

        when(studentPerformanceService.getStudentPerformance("student@quizmaster.com"))
                .thenReturn(response);

        mockMvc.perform(get("/api/student/performance")
                        .principal(mockPrincipal))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalAttempts").value(1))
                .andExpect(jsonPath("$.data.passedAttempts").value(1))
                .andExpect(jsonPath("$.data.averagePercentage").value(90.0))
                .andExpect(jsonPath("$.data.categoryPerformance", hasSize(1)))
                .andExpect(jsonPath("$.data.categoryPerformance[0].categoryName").value("JavaScript"))
                .andExpect(jsonPath("$.data.performanceOverTime", hasSize(1)));

        verify(studentPerformanceService, times(1)).getStudentPerformance("student@quizmaster.com");
    }
}
