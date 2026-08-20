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
public class StudentDashboardResponse {

    private Integer totalQuizzesAttempted;
    private Integer totalPassed;
    private Integer totalFailed;
    private Double averageScore;
    private Double highestScore;
    private Integer totalQuestionsAnswered;
    @Builder.Default
    private List<RecentAttemptSummary> recentAttempts = new ArrayList<>();
    @Builder.Default
    private List<ScoreOverTimePoint> scoreOverTime = new ArrayList<>();
    @Builder.Default
    private List<CategoryPerformanceSummary> categoryPerformance = new ArrayList<>();
}
