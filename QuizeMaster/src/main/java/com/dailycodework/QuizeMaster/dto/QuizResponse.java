package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuizStatus;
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
public class QuizResponse {

    private Long id;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private Difficulty difficulty;
    private Integer duration;
    private Double passingPercentage;
    private Integer maxAttempts;
    private QuizStatus status;
    private String thumbnailUrl;
    private int totalQuestions;
    private int totalMarks;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
