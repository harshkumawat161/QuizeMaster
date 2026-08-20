package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.CategoryPerformanceSummary;
import com.dailycodework.QuizeMaster.dto.RecentAttemptSummary;
import com.dailycodework.QuizeMaster.dto.ScoreOverTimePoint;
import com.dailycodework.QuizeMaster.dto.StudentDashboardResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.StudentDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentDashboardServiceImpl implements StudentDashboardService {

    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentDashboardResponse getStudentDashboard(String studentEmail) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        List<QuizAttempt> allAttempts = quizAttemptRepository.findByUserIdOrderByStartedAtDesc(student.getId());

        List<QuizAttempt> finishedAttempts = allAttempts.stream()
                .filter(att -> att.getStatus() == AttemptStatus.COMPLETED || att.getStatus() == AttemptStatus.TIME_EXPIRED)
                .toList();

        int totalAttempted = allAttempts.size();
        int totalPassed = (int) finishedAttempts.stream()
                .filter(att -> Boolean.TRUE.equals(att.getPassed()))
                .count();

        int totalFailed = (int) finishedAttempts.stream()
                .filter(att -> !Boolean.TRUE.equals(att.getPassed()))
                .count();

        double averageScore = finishedAttempts.isEmpty() ? 0.0 : finishedAttempts.stream()
                .mapToDouble(att -> att.getPercentage() != null ? att.getPercentage() : 0.0)
                .average()
                .orElse(0.0);
        averageScore = Math.round(averageScore * 100.0) / 100.0;

        double highestScore = finishedAttempts.isEmpty() ? 0.0 : finishedAttempts.stream()
                .mapToDouble(att -> att.getPercentage() != null ? att.getPercentage() : 0.0)
                .max()
                .orElse(0.0);
        highestScore = Math.round(highestScore * 100.0) / 100.0;

        int totalQuestionsAnswered = finishedAttempts.stream()
                .mapToInt(att -> (att.getCorrectAnswers() != null ? att.getCorrectAnswers() : 0)
                        + (att.getIncorrectAnswers() != null ? att.getIncorrectAnswers() : 0))
                .sum();

        // 1. Recent Attempts (top 5)
        List<RecentAttemptSummary> recentAttempts = allAttempts.stream()
                .limit(5)
                .map(att -> RecentAttemptSummary.builder()
                        .attemptId(att.getId())
                        .quizId(att.getQuiz() != null ? att.getQuiz().getId() : null)
                        .quizTitle(att.getQuiz() != null ? att.getQuiz().getTitle() : null)
                        .attemptNumber(att.getAttemptNumber())
                        .score(att.getScore())
                        .totalMarks(att.getTotalMarks())
                        .percentage(att.getPercentage())
                        .passed(att.getPassed())
                        .status(att.getStatus())
                        .attemptedAt(att.getStartedAt())
                        .build())
                .toList();

        // 2. Score Over Time (ordered chronologically)
        List<ScoreOverTimePoint> scoreOverTime = finishedAttempts.stream()
                .sorted(Comparator.comparing(QuizAttempt::getStartedAt))
                .map(att -> ScoreOverTimePoint.builder()
                        .attemptId(att.getId())
                        .quizTitle(att.getQuiz() != null ? att.getQuiz().getTitle() : null)
                        .date(att.getStartedAt())
                        .percentage(att.getPercentage())
                        .score(att.getScore())
                        .build())
                .toList();

        // 3. Category Performance Breakdown
        Map<Long, List<QuizAttempt>> categoryMap = new HashMap<>();
        Map<Long, String> categoryNameMap = new HashMap<>();

        for (QuizAttempt att : finishedAttempts) {
            Quiz quiz = att.getQuiz();
            if (quiz != null && quiz.getCategory() != null) {
                Category cat = quiz.getCategory();
                categoryMap.computeIfAbsent(cat.getId(), k -> new ArrayList<>()).add(att);
                categoryNameMap.putIfAbsent(cat.getId(), cat.getName());
            }
        }

        List<CategoryPerformanceSummary> categoryPerformance = new ArrayList<>();
        for (Map.Entry<Long, List<QuizAttempt>> entry : categoryMap.entrySet()) {
            Long catId = entry.getKey();
            String catName = categoryNameMap.get(catId);
            List<QuizAttempt> catAttempts = entry.getValue();

            int catAttempted = catAttempts.size();
            int catPassed = (int) catAttempts.stream().filter(a -> Boolean.TRUE.equals(a.getPassed())).count();
            double catAvg = catAttempts.stream()
                    .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            catAvg = Math.round(catAvg * 100.0) / 100.0;

            categoryPerformance.add(CategoryPerformanceSummary.builder()
                    .categoryId(catId)
                    .categoryName(catName)
                    .quizzesAttempted(catAttempted)
                    .quizzesPassed(catPassed)
                    .averagePercentage(catAvg)
                    .build());
        }

        return StudentDashboardResponse.builder()
                .totalQuizzesAttempted(totalAttempted)
                .totalPassed(totalPassed)
                .totalFailed(totalFailed)
                .averageScore(averageScore)
                .highestScore(highestScore)
                .totalQuestionsAnswered(totalQuestionsAnswered)
                .recentAttempts(recentAttempts)
                .scoreOverTime(scoreOverTime)
                .categoryPerformance(categoryPerformance)
                .build();
    }
}
