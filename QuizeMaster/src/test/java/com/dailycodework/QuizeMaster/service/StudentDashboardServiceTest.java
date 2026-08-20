package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.StudentDashboardResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.StudentDashboardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentDashboardServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private StudentDashboardServiceImpl studentDashboardService;

    @Test
    @DisplayName("Get Student Dashboard - Computes Analytics, Score Over Time, and Category Breakdown")
    void testGetStudentDashboard_Success_WithAttempts() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Category catJava = Category.builder().id(1L).name("Java").build();
        Category catSpring = Category.builder().id(2L).name("Spring").build();

        Quiz quiz1 = Quiz.builder().id(101L).title("Java Basics").category(catJava).build();
        Quiz quiz2 = Quiz.builder().id(102L).title("Spring Security").category(catSpring).build();

        QuizAttempt attempt1 = QuizAttempt.builder()
                .id(1L)
                .quiz(quiz1)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(8)
                .totalMarks(10)
                .percentage(80.0)
                .passed(true)
                .correctAnswers(8)
                .incorrectAnswers(2)
                .startedAt(LocalDateTime.now().minusDays(2))
                .build();

        QuizAttempt attempt2 = QuizAttempt.builder()
                .id(2L)
                .quiz(quiz2)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(10)
                .totalMarks(10)
                .percentage(100.0)
                .passed(true)
                .correctAnswers(10)
                .incorrectAnswers(0)
                .startedAt(LocalDateTime.now().minusDays(1))
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(10L)).thenReturn(List.of(attempt2, attempt1));

        StudentDashboardResponse response = studentDashboardService.getStudentDashboard("student@quizmaster.com");

        assertNotNull(response);
        assertEquals(2, response.getTotalQuizzesAttempted());
        assertEquals(2, response.getTotalPassed());
        assertEquals(0, response.getTotalFailed());
        assertEquals(90.0, response.getAverageScore()); // (80 + 100) / 2
        assertEquals(100.0, response.getHighestScore());
        assertEquals(20, response.getTotalQuestionsAnswered());
        assertEquals(2, response.getRecentAttempts().size());
        assertEquals(2, response.getScoreOverTime().size());
        assertEquals(2, response.getCategoryPerformance().size());
    }

    @Test
    @DisplayName("Get Student Dashboard - Handles Empty Attempts (Returns Zeroed Metrics)")
    void testGetStudentDashboard_Empty_NoAttempts() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(10L)).thenReturn(List.of());

        StudentDashboardResponse response = studentDashboardService.getStudentDashboard("student@quizmaster.com");

        assertNotNull(response);
        assertEquals(0, response.getTotalQuizzesAttempted());
        assertEquals(0, response.getTotalPassed());
        assertEquals(0, response.getTotalFailed());
        assertEquals(0.0, response.getAverageScore());
        assertEquals(0.0, response.getHighestScore());
        assertEquals(0, response.getTotalQuestionsAnswered());
        assertTrue(response.getRecentAttempts().isEmpty());
        assertTrue(response.getScoreOverTime().isEmpty());
        assertTrue(response.getCategoryPerformance().isEmpty());
    }

    @Test
    @DisplayName("Get Student Dashboard - Throws ResourceNotFoundException when user not found")
    void testGetStudentDashboard_UserNotFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@quizmaster.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> studentDashboardService.getStudentDashboard("unknown@quizmaster.com"));
    }
}
