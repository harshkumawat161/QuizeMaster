package com.dailycodework.QuizeMaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPerformanceResponse {

    private Long userId;
    private String userName;
    private String userEmail;
    @Builder.Default
    private Integer totalQuizzesAttempted = 0;
    @Builder.Default
    private Integer totalQuizzesPassed = 0;
    @Builder.Default
    private Double averageScorePercentage = 0.0;
    @Builder.Default
    private Double highestScorePercentage = 0.0;
}
