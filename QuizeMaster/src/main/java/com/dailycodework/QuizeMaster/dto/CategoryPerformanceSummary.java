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
public class CategoryPerformanceSummary {

    private Long categoryId;
    private String categoryName;
    private Integer quizzesAttempted;
    private Integer quizzesPassed;
    private Double averagePercentage;
}
