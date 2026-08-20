package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.AdminDashboardResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.AdminAnalyticsServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuestionRepository questionRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private AdminAnalyticsServiceImpl adminAnalyticsService;

    @Test
    @DisplayName("Get Admin Analytics - Computes KPIs, Trends, and Popular Rankings from Database")
    void testGetAdminAnalytics_Success() {
        when(userRepository.countByRole(Role.STUDENT)).thenReturn(50L);
        when(userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.ACTIVE)).thenReturn(45L);
        when(userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.INACTIVE)).thenReturn(5L);

        when(quizRepository.count()).thenReturn(20L);
        when(quizRepository.countByStatus(QuizStatus.PUBLISHED)).thenReturn(15L);
        when(quizRepository.countByStatus(QuizStatus.DRAFT)).thenReturn(3L);
        when(quizRepository.countByStatus(QuizStatus.UNPUBLISHED)).thenReturn(2L);
        when(questionRepository.count()).thenReturn(120L);

        when(quizAttemptRepository.count()).thenReturn(250L);
        when(quizAttemptRepository.countByPassedAndStatusIn(eq(true), anyCollection())).thenReturn(200L);
        when(quizAttemptRepository.countByPassedAndStatusIn(eq(false), anyCollection())).thenReturn(50L);
        when(quizAttemptRepository.findAveragePercentageByStatusIn(anyCollection())).thenReturn(82.456);

        // Mock database popular quizzes query: [quizId, quizTitle, categoryName, attemptCount, averageScore]
        Object[] quizRow = new Object[]{1L, "Java Basics", "Java", 150L, 85.5};
        when(quizAttemptRepository.findMostPopularQuizzes()).thenReturn(java.util.Collections.singletonList(quizRow));

        // Mock database popular categories query: [categoryId, categoryName, quizCount, attemptCount]
        Object[] catRow = new Object[]{1L, "Java", 5L, 200L};
        when(quizAttemptRepository.findMostPopularCategories()).thenReturn(java.util.Collections.singletonList(catRow));

        User student1 = User.builder().id(1L).createdAt(LocalDateTime.now()).role(Role.STUDENT).build();
        when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of(student1));

        QuizAttempt attempt1 = QuizAttempt.builder()
                .id(100L)
                .startedAt(LocalDateTime.now())
                .percentage(85.0)
                .status(AttemptStatus.COMPLETED)
                .build();
        when(quizAttemptRepository.findCompletedAttempts(anyCollection())).thenReturn(List.of(attempt1));

        AdminDashboardResponse response = adminAnalyticsService.getAdminAnalytics();

        assertNotNull(response);
        assertEquals(50L, response.getTotalStudents());
        assertEquals(45L, response.getActiveStudents());
        assertEquals(5L, response.getInactiveStudents());
        assertEquals(20L, response.getTotalQuizzes());
        assertEquals(15L, response.getPublishedQuizzes());
        assertEquals(3L, response.getDraftQuizzes());
        assertEquals(2L, response.getUnpublishedQuizzes());
        assertEquals(120L, response.getTotalQuestions());
        assertEquals(250L, response.getTotalAttempts());
        assertEquals(200L, response.getTotalPassed());
        assertEquals(50L, response.getTotalFailed());
        assertEquals(82.46, response.getAverageScore());
        assertEquals(80.0, response.getPassPercentage()); // (200 / 250) * 100 = 80.0

        assertEquals(1, response.getMostPopularQuizzes().size());
        assertEquals("Java Basics", response.getMostPopularQuizzes().get(0).getQuizTitle());
        assertEquals(150L, response.getMostPopularQuizzes().get(0).getAttemptCount());

        assertEquals(1, response.getMostPopularCategories().size());
        assertEquals("Java", response.getMostPopularCategories().get(0).getCategoryName());
        assertEquals(5L, response.getMostPopularCategories().get(0).getQuizCount());

        assertFalse(response.getStudentRegistrationTrend().isEmpty());
        assertFalse(response.getQuizAttemptsTrend().isEmpty());
    }

    @Test
    @DisplayName("Get Admin Analytics - Handles Empty Database Gracefully")
    void testGetAdminAnalytics_EmptyData() {
        when(userRepository.countByRole(Role.STUDENT)).thenReturn(0L);
        when(userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.ACTIVE)).thenReturn(0L);
        when(userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.INACTIVE)).thenReturn(0L);

        when(quizRepository.count()).thenReturn(0L);
        when(quizRepository.countByStatus(QuizStatus.PUBLISHED)).thenReturn(0L);
        when(quizRepository.countByStatus(QuizStatus.DRAFT)).thenReturn(0L);
        when(quizRepository.countByStatus(QuizStatus.UNPUBLISHED)).thenReturn(0L);
        when(questionRepository.count()).thenReturn(0L);

        when(quizAttemptRepository.count()).thenReturn(0L);
        when(quizAttemptRepository.countByPassedAndStatusIn(eq(true), anyCollection())).thenReturn(0L);
        when(quizAttemptRepository.countByPassedAndStatusIn(eq(false), anyCollection())).thenReturn(0L);
        when(quizAttemptRepository.findAveragePercentageByStatusIn(anyCollection())).thenReturn(null);

        when(quizAttemptRepository.findMostPopularQuizzes()).thenReturn(List.of());
        when(quizAttemptRepository.findMostPopularCategories()).thenReturn(List.of());
        when(userRepository.findByRole(Role.STUDENT)).thenReturn(List.of());
        when(quizAttemptRepository.findCompletedAttempts(anyCollection())).thenReturn(List.of());

        AdminDashboardResponse response = adminAnalyticsService.getAdminAnalytics();

        assertNotNull(response);
        assertEquals(0L, response.getTotalStudents());
        assertEquals(0.0, response.getAverageScore());
        assertEquals(0.0, response.getPassPercentage());
        assertTrue(response.getMostPopularQuizzes().isEmpty());
        assertTrue(response.getMostPopularCategories().isEmpty());
    }
}
