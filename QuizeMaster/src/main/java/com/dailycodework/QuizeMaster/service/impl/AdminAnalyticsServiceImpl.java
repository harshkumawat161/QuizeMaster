package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.AdminDashboardResponse;
import com.dailycodework.QuizeMaster.dto.AverageScorePoint;
import com.dailycodework.QuizeMaster.dto.PopularCategoryMetric;
import com.dailycodework.QuizeMaster.dto.PopularQuizMetric;
import com.dailycodework.QuizeMaster.dto.TimeCountPoint;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.repository.QuestionRepository;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.QuizRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.AdminAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminAnalyticsServiceImpl implements AdminAnalyticsService {

    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public AdminDashboardResponse getAdminAnalytics() {
        // 1. Student KPIs
        long totalStudents = userRepository.countByRole(Role.STUDENT);
        long activeStudents = userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.ACTIVE);
        long inactiveStudents = userRepository.countByRoleAndStatus(Role.STUDENT, UserStatus.INACTIVE);

        // 2. Quiz & Question KPIs
        long totalQuizzes = quizRepository.count();
        long publishedQuizzes = quizRepository.countByStatus(QuizStatus.PUBLISHED);
        long draftQuizzes = quizRepository.countByStatus(QuizStatus.DRAFT);
        long unpublishedQuizzes = quizRepository.countByStatus(QuizStatus.UNPUBLISHED);
        long totalQuestions = questionRepository.count();

        // 3. Attempt & Evaluation KPIs
        long totalAttempts = quizAttemptRepository.count();
        List<AttemptStatus> completedStatuses = List.of(AttemptStatus.COMPLETED, AttemptStatus.TIME_EXPIRED);
        long totalPassed = quizAttemptRepository.countByPassedAndStatusIn(true, completedStatuses);
        long totalFailed = quizAttemptRepository.countByPassedAndStatusIn(false, completedStatuses);

        Double avgPercentage = quizAttemptRepository.findAveragePercentageByStatusIn(completedStatuses);
        double averageScore = avgPercentage != null ? Math.round(avgPercentage * 100.0) / 100.0 : 0.0;

        long completedTotal = totalPassed + totalFailed;
        double passPercentage = completedTotal > 0
                ? Math.round(((double) totalPassed / completedTotal * 100.0) * 100.0) / 100.0
                : 0.0;

        // 4. Most Popular Quizzes (from database aggregation query)
        List<Object[]> popularQuizzesRaw = quizAttemptRepository.findMostPopularQuizzes();
        List<PopularQuizMetric> mostPopularQuizzes = popularQuizzesRaw.stream()
                .limit(10)
                .map(row -> {
                    Long qId = ((Number) row[0]).longValue();
                    String qTitle = (String) row[1];
                    String cName = (String) row[2];
                    Long attCount = ((Number) row[3]).longValue();
                    Double qAvg = row[4] != null ? Math.round(((Number) row[4]).doubleValue() * 100.0) / 100.0 : 0.0;

                    return PopularQuizMetric.builder()
                            .quizId(qId)
                            .quizTitle(qTitle)
                            .categoryName(cName)
                            .attemptCount(attCount)
                            .averageScore(qAvg)
                            .build();
                })
                .toList();

        // 5. Most Popular Categories (from database aggregation query)
        List<Object[]> popularCategoriesRaw = quizAttemptRepository.findMostPopularCategories();
        List<PopularCategoryMetric> mostPopularCategories = popularCategoriesRaw.stream()
                .limit(10)
                .map(row -> {
                    Long cId = ((Number) row[0]).longValue();
                    String cName = (String) row[1];
                    Long qCount = ((Number) row[2]).longValue();
                    Long attCount = ((Number) row[3]).longValue();

                    return PopularCategoryMetric.builder()
                            .categoryId(cId)
                            .categoryName(cName)
                            .quizCount(qCount)
                            .attemptCount(attCount)
                            .build();
                })
                .toList();

        // 6. Student Registration Trend
        List<User> students = userRepository.findByRole(Role.STUDENT);
        Map<LocalDate, Long> registrationMap = students.stream()
                .filter(u -> u.getCreatedAt() != null)
                .collect(Collectors.groupingBy(u -> u.getCreatedAt().toLocalDate(), TreeMap::new, Collectors.counting()));

        List<TimeCountPoint> studentRegistrationTrend = registrationMap.entrySet().stream()
                .map(entry -> TimeCountPoint.builder()
                        .date(entry.getKey().toString())
                        .count(entry.getValue())
                        .build())
                .toList();

        // 7. Quiz Attempts Trend & Average Scores Over Time
        List<QuizAttempt> completedAttempts = quizAttemptRepository.findCompletedAttempts(completedStatuses);

        Map<LocalDate, List<QuizAttempt>> attemptsByDate = completedAttempts.stream()
                .filter(a -> a.getStartedAt() != null)
                .collect(Collectors.groupingBy(a -> a.getStartedAt().toLocalDate(), TreeMap::new, Collectors.toList()));

        List<TimeCountPoint> quizAttemptsTrend = new ArrayList<>();
        List<AverageScorePoint> averageScoresOverTime = new ArrayList<>();

        for (Map.Entry<LocalDate, List<QuizAttempt>> entry : attemptsByDate.entrySet()) {
            String dateStr = entry.getKey().toString();
            List<QuizAttempt> dayAttempts = entry.getValue();

            quizAttemptsTrend.add(TimeCountPoint.builder()
                    .date(dateStr)
                    .count((long) dayAttempts.size())
                    .build());

            double dayAvg = dayAttempts.stream()
                    .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            dayAvg = Math.round(dayAvg * 100.0) / 100.0;

            averageScoresOverTime.add(AverageScorePoint.builder()
                    .date(dateStr)
                    .averageScore(dayAvg)
                    .build());
        }

        return AdminDashboardResponse.builder()
                .totalStudents(totalStudents)
                .activeStudents(activeStudents)
                .inactiveStudents(inactiveStudents)
                .totalQuizzes(totalQuizzes)
                .publishedQuizzes(publishedQuizzes)
                .draftQuizzes(draftQuizzes)
                .unpublishedQuizzes(unpublishedQuizzes)
                .totalQuestions(totalQuestions)
                .totalAttempts(totalAttempts)
                .averageScore(averageScore)
                .totalPassed(totalPassed)
                .totalFailed(totalFailed)
                .passPercentage(passPercentage)
                .studentRegistrationTrend(studentRegistrationTrend)
                .quizAttemptsTrend(quizAttemptsTrend)
                .averageScoresOverTime(averageScoresOverTime)
                .mostPopularQuizzes(mostPopularQuizzes)
                .mostPopularCategories(mostPopularCategories)
                .build();
    }
}
