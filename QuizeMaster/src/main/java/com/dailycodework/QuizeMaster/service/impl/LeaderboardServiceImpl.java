package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.LeaderboardEntryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.LeaderboardType;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.service.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {

    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<LeaderboardEntryResponse> getLeaderboard(
            LeaderboardType type,
            Long categoryId,
            int page,
            int size) {

        if (type == null) {
            type = LeaderboardType.OVERALL;
        }

        LocalDateTime startDate = switch (type) {
            case WEEKLY -> LocalDateTime.now().minusDays(7);
            case MONTHLY -> LocalDateTime.now().minusDays(30);
            case OVERALL, CATEGORY -> null;
        };

        List<AttemptStatus> completedStatuses = List.of(AttemptStatus.COMPLETED, AttemptStatus.TIME_EXPIRED);
        List<QuizAttempt> attempts;

        if (startDate != null && categoryId != null) {
            attempts = quizAttemptRepository.findCompletedAttemptsSinceAndCategory(completedStatuses, startDate, categoryId);
        } else if (startDate != null) {
            attempts = quizAttemptRepository.findCompletedAttemptsSince(completedStatuses, startDate);
        } else if (categoryId != null) {
            attempts = quizAttemptRepository.findCompletedAttemptsByCategory(completedStatuses, categoryId);
        } else {
            attempts = quizAttemptRepository.findCompletedAttempts(completedStatuses);
        }

        // Group attempts by user
        Map<Long, List<QuizAttempt>> userAttemptsMap = new HashMap<>();
        Map<Long, String> userNamesMap = new HashMap<>();

        for (QuizAttempt attempt : attempts) {
            User user = attempt.getUser();
            if (user != null) {
                userAttemptsMap.computeIfAbsent(user.getId(), k -> new ArrayList<>()).add(attempt);
                userNamesMap.putIfAbsent(user.getId(), user.getName());
            }
        }

        List<LeaderboardEntryResponse> rawEntries = new ArrayList<>();
        for (Map.Entry<Long, List<QuizAttempt>> entry : userAttemptsMap.entrySet()) {
            Long userId = entry.getKey();
            String userName = userNamesMap.get(userId);
            List<QuizAttempt> userAttempts = entry.getValue();

            double avgScore = userAttempts.stream()
                    .mapToDouble(a -> a.getPercentage() != null ? a.getPercentage() : 0.0)
                    .average()
                    .orElse(0.0);
            avgScore = Math.round(avgScore * 100.0) / 100.0;

            rawEntries.add(LeaderboardEntryResponse.builder()
                    .userId(userId)
                    .studentName(userName)
                    .averageScore(avgScore)
                    .quizzesCompleted((long) userAttempts.size())
                    .build());
        }

        // Ranking and Tie-Breaking:
        // 1. Average percentage descending
        // 2. Number of completed quizzes descending (tie-breaker)
        // 3. Student name ascending
        rawEntries.sort(
                Comparator.comparingDouble(LeaderboardEntryResponse::getAverageScore).reversed()
                        .thenComparing(Comparator.comparingLong(LeaderboardEntryResponse::getQuizzesCompleted).reversed())
                        .thenComparing(LeaderboardEntryResponse::getStudentName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
        );

        // Assign ranks
        for (int i = 0; i < rawEntries.size(); i++) {
            rawEntries.get(i).setRank(i + 1);
        }

        // Apply pagination
        int start = Math.min(page * size, rawEntries.size());
        int end = Math.min(start + size, rawEntries.size());
        List<LeaderboardEntryResponse> pageContent = rawEntries.subList(start, end);

        Pageable pageable = PageRequest.of(page, size);
        return PageResponse.of(new PageImpl<>(pageContent, pageable, rawEntries.size()));
    }
}
