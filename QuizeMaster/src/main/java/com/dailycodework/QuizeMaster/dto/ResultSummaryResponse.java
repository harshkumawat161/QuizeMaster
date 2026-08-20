package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.AttemptStatus;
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
public class ResultSummaryResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer attemptNumber;
    private Integer totalQuestions;
    private Integer correctAnswers;
    private Integer incorrectAnswers;
    private Integer unanswered;
    private Integer totalMarks;
    private Integer obtainedMarks;
    private Double percentage;
    private Double passingPercentage;
    private Boolean passed;
    private AttemptStatus status;
    private Integer timeTakenSeconds;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
