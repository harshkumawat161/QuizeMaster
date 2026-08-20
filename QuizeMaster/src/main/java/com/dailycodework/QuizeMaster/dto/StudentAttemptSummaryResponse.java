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
public class StudentAttemptSummaryResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer attemptNumber;
    private AttemptStatus status;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Boolean passed;
    private Integer timeTakenSeconds;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
}
