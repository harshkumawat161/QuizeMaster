package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.LeaderboardEntryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.LeaderboardType;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.service.impl.LeaderboardServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaderboardServiceTest {

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private LeaderboardServiceImpl leaderboardService;

    @Test
    @DisplayName("Leaderboard Ranking - Primary sort by average percentage score")
    void testGetLeaderboard_RankingOrder_PrimaryAverageScore() {
        User user1 = User.builder().id(1L).name("Alice").build();
        User user2 = User.builder().id(2L).name("Bob").build();

        Quiz quiz = Quiz.builder().id(100L).build();

        // Alice: 80%
        QuizAttempt attemptAlice = QuizAttempt.builder()
                .id(10L).user(user1).quiz(quiz).status(AttemptStatus.COMPLETED).percentage(80.0).build();

        // Bob: 95%
        QuizAttempt attemptBob = QuizAttempt.builder()
                .id(20L).user(user2).quiz(quiz).status(AttemptStatus.COMPLETED).percentage(95.0).build();

        when(quizAttemptRepository.findCompletedAttempts(anyCollection()))
                .thenReturn(List.of(attemptAlice, attemptBob));

        PageResponse<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard(
                LeaderboardType.OVERALL, null, 0, 10);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        // Bob should be Rank 1 (95%)
        assertEquals(1, result.getContent().get(0).getRank());
        assertEquals("Bob", result.getContent().get(0).getStudentName());
        assertEquals(95.0, result.getContent().get(0).getAverageScore());

        // Alice should be Rank 2 (80%)
        assertEquals(2, result.getContent().get(1).getRank());
        assertEquals("Alice", result.getContent().get(1).getStudentName());
        assertEquals(80.0, result.getContent().get(1).getAverageScore());
    }

    @Test
    @DisplayName("Leaderboard Tie-Breaking - Same average percentage breaks tie with more quizzes completed")
    void testGetLeaderboard_TieBreaking_MoreQuizzesCompletedWins() {
        User user1 = User.builder().id(1L).name("Alice").build();
        User user2 = User.builder().id(2L).name("Bob").build();

        Quiz quiz1 = Quiz.builder().id(101L).build();
        Quiz quiz2 = Quiz.builder().id(102L).build();

        // Alice: 2 quizzes completed, avg = 90% (90 + 90) / 2
        QuizAttempt a1 = QuizAttempt.builder().id(1L).user(user1).quiz(quiz1).percentage(90.0).status(AttemptStatus.COMPLETED).build();
        QuizAttempt a2 = QuizAttempt.builder().id(2L).user(user1).quiz(quiz2).percentage(90.0).status(AttemptStatus.COMPLETED).build();

        // Bob: 1 quiz completed, avg = 90% (90) / 1
        QuizAttempt b1 = QuizAttempt.builder().id(3L).user(user2).quiz(quiz1).percentage(90.0).status(AttemptStatus.COMPLETED).build();

        when(quizAttemptRepository.findCompletedAttempts(anyCollection()))
                .thenReturn(List.of(a1, a2, b1));

        PageResponse<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard(
                LeaderboardType.OVERALL, null, 0, 10);

        assertNotNull(result);
        assertEquals(2, result.getContent().size());

        // Alice should be Rank 1 because she completed 2 quizzes vs Bob's 1 quiz (both at 90%)
        assertEquals(1, result.getContent().get(0).getRank());
        assertEquals("Alice", result.getContent().get(0).getStudentName());
        assertEquals(90.0, result.getContent().get(0).getAverageScore());
        assertEquals(2L, result.getContent().get(0).getQuizzesCompleted());

        // Bob should be Rank 2
        assertEquals(2, result.getContent().get(1).getRank());
        assertEquals("Bob", result.getContent().get(1).getStudentName());
        assertEquals(90.0, result.getContent().get(1).getAverageScore());
        assertEquals(1L, result.getContent().get(1).getQuizzesCompleted());
    }

    @Test
    @DisplayName("Leaderboard Category Filter - Queries category specific attempts")
    void testGetLeaderboard_CategoryFiltering() {
        Category javaCategory = Category.builder().id(5L).name("Java").build();
        Quiz javaQuiz = Quiz.builder().id(100L).category(javaCategory).build();
        User user = User.builder().id(1L).name("Charlie").build();

        QuizAttempt attempt = QuizAttempt.builder()
                .id(1L)
                .user(user)
                .quiz(javaQuiz)
                .status(AttemptStatus.COMPLETED)
                .percentage(88.0)
                .build();

        when(quizAttemptRepository.findCompletedAttemptsByCategory(anyCollection(), eq(5L)))
                .thenReturn(List.of(attempt));

        PageResponse<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard(
                LeaderboardType.CATEGORY, 5L, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("Charlie", result.getContent().get(0).getStudentName());
        assertEquals(88.0, result.getContent().get(0).getAverageScore());
        verify(quizAttemptRepository, times(1)).findCompletedAttemptsByCategory(anyCollection(), eq(5L));
    }

    @Test
    @DisplayName("Leaderboard Period Filter - Queries weekly attempts")
    void testGetLeaderboard_WeeklyPeriodFiltering() {
        User user = User.builder().id(1L).name("David").build();
        QuizAttempt attempt = QuizAttempt.builder()
                .id(1L)
                .user(user)
                .status(AttemptStatus.COMPLETED)
                .percentage(92.0)
                .build();

        when(quizAttemptRepository.findCompletedAttemptsSince(anyCollection(), any(LocalDateTime.class)))
                .thenReturn(List.of(attempt));

        PageResponse<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard(
                LeaderboardType.WEEKLY, null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        assertEquals("David", result.getContent().get(0).getStudentName());
        verify(quizAttemptRepository, times(1)).findCompletedAttemptsSince(anyCollection(), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Leaderboard Empty - Returns empty page when no completed attempts exist")
    void testGetLeaderboard_EmptyAttempts() {
        when(quizAttemptRepository.findCompletedAttempts(anyCollection()))
                .thenReturn(List.of());

        PageResponse<LeaderboardEntryResponse> result = leaderboardService.getLeaderboard(
                LeaderboardType.OVERALL, null, 0, 10);

        assertNotNull(result);
        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());
    }
}
