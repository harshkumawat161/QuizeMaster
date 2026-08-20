package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.Difficulty;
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
public class StudentQuizDetailResponse {

    private Long id;
    private String title;
    private String description;
    private Long categoryId;
    private String categoryName;
    private Difficulty difficulty;
    private Integer duration;
    private Double passingPercentage;
    private Integer maxAttempts;
    private Integer totalQuestions;
    private Integer totalMarks;
    private String thumbnailUrl;
    private Integer remainingAttempts;
    @Builder.Default
    private List<StudentQuestionResponse> questions = new ArrayList<>();
    private LocalDateTime createdAt;
}
