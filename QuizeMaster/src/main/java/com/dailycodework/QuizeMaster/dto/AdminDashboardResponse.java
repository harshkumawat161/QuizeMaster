package com.dailycodework.QuizeMaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminDashboardResponse {

    private Long totalStudents;
    private Long activeStudents;
    private Long inactiveStudents;
    private Long totalQuizzes;
    private Long publishedQuizzes;
    private Long draftQuizzes;
    private Long unpublishedQuizzes;
    private Long totalQuestions;
    private Long totalAttempts;
    private Double averageScore;
    private Long totalPassed;
    private Long totalFailed;
    private Double passPercentage;
    @Builder.Default
    private List<TimeCountPoint> studentRegistrationTrend = new ArrayList<>();
    @Builder.Default
    private List<TimeCountPoint> quizAttemptsTrend = new ArrayList<>();
    @Builder.Default
    private List<AverageScorePoint> averageScoresOverTime = new ArrayList<>();
    @Builder.Default
    private List<PopularQuizMetric> mostPopularQuizzes = new ArrayList<>();
    @Builder.Default
    private List<PopularCategoryMetric> mostPopularCategories = new ArrayList<>();
}
