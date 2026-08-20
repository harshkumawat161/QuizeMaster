package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.CategoryPerformanceMetric;
import com.dailycodework.QuizeMaster.dto.PerformanceTimelinePoint;
import com.dailycodework.QuizeMaster.dto.StudentPerformanceAnalyticsResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.Category;
import com.dailycodework.QuizeMaster.entity.Quiz;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.StudentPerformanceService;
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
public class StudentPerformanceServiceImpl implements StudentPerformanceService {

    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public StudentPerformanceAnalyticsResponse getStudentPerformance(String studentEmail) {
        User student = userRepository.findByEmailIgnoreCase(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", studentEmail));

        List<QuizAttempt> allAttempts = quizAttemptRepository.findByUserIdOrderByStartedAtDesc(student.getId());

        // Performance metrics calculate across completed/expired attempts only
        List<QuizAttempt> completedAttempts = allAttempts.stream()
                .filter(att -> att.getStatus() == AttemptStatus.COMPLETED || att.getStatus() == AttemptStatus.TIME_EXPIRED)
                .toList();

        int totalAttempts = completedAttempts.size();
        int passedAttempts = (int) completedAttempts.stream()
                .filter(att -> Boolean.TRUE.equals(att.getPassed()))
                .count();
        int failedAttempts = totalAttempts - passedAttempts;

        double averageScore = completedAttempts.isEmpty() ? 0.0 : completedAttempts.stream()
                .mapToDouble(att -> att.getScore() != null ? att.getScore() : 0)
                .average()
                .orElse(0.0);
        averageScore = Math.round(averageScore * 100.0) / 100.0;

        double highestScore = completedAttempts.isEmpty() ? 0.0 : completedAttempts.stream()
                .mapToDouble(att -> att.getScore() != null ? att.getScore() : 0)
                .max()
                .orElse(0.0);
        highestScore = Math.round(highestScore * 100.0) / 100.0;

        double lowestScore = completedAttempts.isEmpty() ? 0.0 : completedAttempts.stream()
                .mapToDouble(att -> att.getScore() != null ? att.getScore() : 0)
                .min()
                .orElse(0.0);
        lowestScore = Math.round(lowestScore * 100.0) / 100.0;

        double averagePercentage = completedAttempts.isEmpty() ? 0.0 : completedAttempts.stream()
                .mapToDouble(att -> att.getPercentage() != null ? att.getPercentage() : 0.0)
                .average()
                .orElse(0.0);
        averagePercentage = Math.round(averagePercentage * 100.0) / 100.0;

        // 1. Performance Over Time (Chronological order)
        List<PerformanceTimelinePoint> performanceOverTime = completedAttempts.stream()
                .sorted(Comparator.comparing(QuizAttempt::getStartedAt))
                .map(att -> PerformanceTimelinePoint.builder()
                        .attemptId(att.getId())
                        .quizTitle(att.getQuiz() != null ? att.getQuiz().getTitle() : null)
                        .date(att.getStartedAt())
                        .score(att.getScore())
                        .totalMarks(att.getTotalMarks())
                        .percentage(att.getPercentage())
                        .passed(att.getPassed())
                        .build())
                .toList();

        // 2. Category-wise Performance Breakdown
        Map<Long, List<QuizAttempt>> categoryAttemptsMap = new HashMap<>();
        Map<Long, String> categoryNamesMap = new HashMap<>();

        for (QuizAttempt att : completedAttempts) {
            Quiz quiz = att.getQuiz();
            if (quiz != null && quiz.getCategory() != null) {
                Category cat = quiz.getCategory();
                categoryAttemptsMap.computeIfAbsent(cat.getId(), k -> new ArrayList<>()).add(att);
                categoryNamesMap.putIfAbsent(cat.getId(), cat.getName());
            }
        }

        List<CategoryPerformanceMetric> categoryPerformance = new ArrayList<>();
        for (Map.Entry<Long, List<QuizAttempt>> entry : categoryAttemptsMap.entrySet()) {
            Long catId = entry.getKey();
            String catName = categoryNamesMap.get(catId);
            List<QuizAttempt> catAttempts = entry.getValue();

            int quizzesAttempted = catAttempts.size();
            int quizzesPassed = (int) catAttempts.stream().filter(a -> Boolean.TRUE.equals(a.getPassed())).count();

            double catAvg = catAttempts.stream()
                    .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            catAvg = Math.round(catAvg * 100.0) / 100.0;

            double catHighest = catAttempts.stream()
                    .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                    .max()
                    .orElse(0.0);
            catHighest = Math.round(catHighest * 100.0) / 100.0;

            categoryPerformance.add(CategoryPerformanceMetric.builder()
                    .categoryId(catId)
                    .categoryName(catName)
                    .quizzesAttempted(quizzesAttempted)
                    .quizzesPassed(quizzesPassed)
                    .averagePercentage(catAvg)
                    .highestPercentage(catHighest)
                    .build());
        }

        return StudentPerformanceAnalyticsResponse.builder()
                .totalAttempts(totalAttempts)
                .passedAttempts(passedAttempts)
                .failedAttempts(failedAttempts)
                .averageScore(averageScore)
                .highestScore(highestScore)
                .lowestScore(lowestScore)
                .averagePercentage(averagePercentage)
                .categoryPerformance(categoryPerformance)
                .performanceOverTime(performanceOverTime)
                .build();
    }
}
