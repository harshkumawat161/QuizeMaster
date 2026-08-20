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
public class StudentPerformanceAnalyticsResponse {

    private Integer totalAttempts;
    private Integer passedAttempts;
    private Integer failedAttempts;
    private Double averageScore;
    private Double highestScore;
    private Double lowestScore;
    private Double averagePercentage;
    @Builder.Default
    private List<CategoryPerformanceMetric> categoryPerformance = new ArrayList<>();
    @Builder.Default
    private List<PerformanceTimelinePoint> performanceOverTime = new ArrayList<>();
}
