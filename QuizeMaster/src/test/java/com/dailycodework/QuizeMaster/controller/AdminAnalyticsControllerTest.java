package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.AdminDashboardResponse;
import com.dailycodework.QuizeMaster.dto.PopularCategoryMetric;
import com.dailycodework.QuizeMaster.dto.PopularQuizMetric;
import com.dailycodework.QuizeMaster.dto.TimeCountPoint;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.AdminAnalyticsService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminAnalyticsService adminAnalyticsService;

    @InjectMocks
    private AdminAnalyticsController adminAnalyticsController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminAnalyticsController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/admin/dashboard - Retrieve Admin Dashboard (200 OK)")
    void testGetAdminDashboard_Success() throws Exception {
        AdminDashboardResponse response = AdminDashboardResponse.builder()
                .totalStudents(50L)
                .activeStudents(45L)
                .inactiveStudents(5L)
                .totalQuizzes(20L)
                .publishedQuizzes(15L)
                .draftQuizzes(3L)
                .unpublishedQuizzes(2L)
                .totalQuestions(120L)
                .totalAttempts(250L)
                .averageScore(78.5)
                .totalPassed(200L)
                .totalFailed(50L)
                .passPercentage(80.0)
                .studentRegistrationTrend(List.of(TimeCountPoint.builder().date("2026-08-19").count(5L).build()))
                .mostPopularQuizzes(List.of(PopularQuizMetric.builder().quizId(1L).quizTitle("Java Basics").build()))
                .mostPopularCategories(List.of(PopularCategoryMetric.builder().categoryId(1L).categoryName("Java").build()))
                .build();

        when(adminAnalyticsService.getAdminAnalytics()).thenReturn(response);

        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalStudents").value(50))
                .andExpect(jsonPath("$.data.publishedQuizzes").value(15))
                .andExpect(jsonPath("$.data.passPercentage").value(80.0))
                .andExpect(jsonPath("$.data.mostPopularQuizzes", hasSize(1)))
                .andExpect(jsonPath("$.data.mostPopularCategories", hasSize(1)));

        verify(adminAnalyticsService, times(1)).getAdminAnalytics();
    }

    @Test
    @DisplayName("GET /api/admin/analytics - Retrieve Admin Analytics (200 OK)")
    void testGetAdminAnalytics_Success() throws Exception {
        AdminDashboardResponse response = AdminDashboardResponse.builder()
                .totalStudents(10L)
                .totalQuizzes(5L)
                .averageScore(82.0)
                .build();

        when(adminAnalyticsService.getAdminAnalytics()).thenReturn(response);

        mockMvc.perform(get("/api/admin/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalStudents").value(10))
                .andExpect(jsonPath("$.data.totalQuizzes").value(5));

        verify(adminAnalyticsService, times(1)).getAdminAnalytics();
    }
}
