package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttemptDetailResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer attemptNumber;
    private AttemptStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime expiresAt;
    private Long remainingTimeSeconds;
    private Integer score;
    private Integer totalMarks;
    private Double percentage;
    private Integer correctAnswers;
    private Integer incorrectAnswers;
    private Integer unanswered;
    private Boolean passed;
    private Integer timeTakenSeconds;
    private LocalDateTime completedAt;
    @Builder.Default
    private List<StudentQuestionResponse> questions = new ArrayList<>();
}
