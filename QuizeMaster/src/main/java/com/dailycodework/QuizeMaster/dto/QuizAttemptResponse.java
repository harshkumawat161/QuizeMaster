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
public class QuizAttemptResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Boolean passed;
    private LocalDateTime attemptedAt;
}
