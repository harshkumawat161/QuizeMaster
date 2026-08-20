package com.dailycodework.QuizeMaster.dto;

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
public class QuizStartResponse {

    private Long attemptId;
    private Long quizId;
    private String quizTitle;
    private Integer attemptNumber;
    private Integer durationMinutes;
    private LocalDateTime startedAt;
    private LocalDateTime expiresAt;
    private Long remainingTimeSeconds;
    @Builder.Default
    private List<StudentQuestionResponse> questions = new ArrayList<>();
}
