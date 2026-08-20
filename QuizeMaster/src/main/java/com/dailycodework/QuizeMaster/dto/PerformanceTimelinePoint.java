package com.dailycodework.QuizeMaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceTimelinePoint {

    private Long attemptId;
    private String quizTitle;
    private LocalDateTime date;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Boolean passed;
}
