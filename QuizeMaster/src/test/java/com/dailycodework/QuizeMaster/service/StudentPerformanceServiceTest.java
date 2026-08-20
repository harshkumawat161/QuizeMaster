package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.StudentPerformanceAnalyticsResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.StudentPerformanceServiceImpl;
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
class StudentPerformanceServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private StudentPerformanceServiceImpl studentPerformanceService;

    @Test
    @DisplayName("Get Student Performance - Calculates Aggregates, Category Mastery, and Chronological Trends")
    void testGetStudentPerformance_Success_WithAttempts() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();
        Category catJS = Category.builder().id(1L).name("JavaScript").build();
        Category catPython = Category.builder().id(2L).name("Python").build();

        Quiz quiz1 = Quiz.builder().id(101L).title("JS Fundamentals").category(catJS).build();
        Quiz quiz2 = Quiz.builder().id(102L).title("JS Advanced").category(catJS).build();
        Quiz quiz3 = Quiz.builder().id(103L).title("Python OOP").category(catPython).build();

        QuizAttempt attempt1 = QuizAttempt.builder()
                .id(1L)
                .quiz(quiz1)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(16)
                .totalMarks(20)
                .percentage(80.0)
                .passed(true)
                .startedAt(LocalDateTime.now().minusDays(3))
                .build();

        QuizAttempt attempt2 = QuizAttempt.builder()
                .id(2L)
                .quiz(quiz2)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(18)
                .totalMarks(20)
                .percentage(90.0)
                .passed(true)
                .startedAt(LocalDateTime.now().minusDays(2))
                .build();

        QuizAttempt attempt3 = QuizAttempt.builder()
                .id(3L)
                .quiz(quiz3)
                .attemptNumber(1)
                .status(AttemptStatus.COMPLETED)
                .score(10)
                .totalMarks(20)
                .percentage(50.0)
                .passed(false)
                .startedAt(LocalDateTime.now().minusDays(1))
                .build();

        QuizAttempt inProgressAttempt = QuizAttempt.builder()
                .id(4L)
                .status(AttemptStatus.IN_PROGRESS)
                .build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(10L))
                .thenReturn(List.of(attempt3, attempt2, attempt1, inProgressAttempt));

        StudentPerformanceAnalyticsResponse response = studentPerformanceService.getStudentPerformance("student@quizmaster.com");

        assertNotNull(response);
        assertEquals(3, response.getTotalAttempts()); // Excludes in-progress attempt
        assertEquals(2, response.getPassedAttempts());
        assertEquals(1, response.getFailedAttempts());
        assertEquals(14.67, response.getAverageScore()); // (16 + 18 + 10) / 3 = 14.67
        assertEquals(18.0, response.getHighestScore());
        assertEquals(10.0, response.getLowestScore());
        assertEquals(73.33, response.getAveragePercentage()); // (80 + 90 + 50) / 3 = 73.33
        assertEquals(2, response.getCategoryPerformance().size());
        assertEquals(3, response.getPerformanceOverTime().size());

        // Verify category metrics
        var jsCat = response.getCategoryPerformance().stream()
                .filter(c -> c.getCategoryName().equals("JavaScript"))
                .findFirst().orElseThrow();
        assertEquals(85.0, jsCat.getAveragePercentage()); // (80 + 90) / 2
        assertEquals(90.0, jsCat.getHighestPercentage());
        assertEquals(2, jsCat.getQuizzesAttempted());
        assertEquals(2, jsCat.getQuizzesPassed());

        var pyCat = response.getCategoryPerformance().stream()
                .filter(c -> c.getCategoryName().equals("Python"))
                .findFirst().orElseThrow();
        assertEquals(50.0, pyCat.getAveragePercentage());
        assertEquals(1, pyCat.getQuizzesAttempted());
        assertEquals(0, pyCat.getQuizzesPassed());
    }

    @Test
    @DisplayName("Get Student Performance - Handles Empty Attempts (Returns Zeroed Metrics)")
    void testGetStudentPerformance_Empty_NoAttempts() {
        User student = User.builder().id(10L).email("student@quizmaster.com").build();

        when(userRepository.findByEmailIgnoreCase("student@quizmaster.com")).thenReturn(Optional.of(student));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(10L)).thenReturn(List.of());

        StudentPerformanceAnalyticsResponse response = studentPerformanceService.getStudentPerformance("student@quizmaster.com");

        assertNotNull(response);
        assertEquals(0, response.getTotalAttempts());
        assertEquals(0, response.getPassedAttempts());
        assertEquals(0, response.getFailedAttempts());
        assertEquals(0.0, response.getAverageScore());
        assertEquals(0.0, response.getHighestScore());
        assertEquals(0.0, response.getLowestScore());
        assertEquals(0.0, response.getAveragePercentage());
        assertTrue(response.getCategoryPerformance().isEmpty());
        assertTrue(response.getPerformanceOverTime().isEmpty());
    }

    @Test
    @DisplayName("Get Student Performance - Throws ResourceNotFoundException when user not found")
    void testGetStudentPerformance_UserNotFound() {
        when(userRepository.findByEmailIgnoreCase("unknown@quizmaster.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> studentPerformanceService.getStudentPerformance("unknown@quizmaster.com"));
    }
}
