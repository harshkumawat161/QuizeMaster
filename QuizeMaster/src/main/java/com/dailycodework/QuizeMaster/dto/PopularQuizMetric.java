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
public class PopularQuizMetric {

    private Long quizId;
    private String quizTitle;
    private String categoryName;
    private Long attemptCount;
    private Double averageScore;
}
