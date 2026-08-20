package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuestionType;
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
public class QuestionResponse {

    private Long id;
    private Long quizId;
    private String quizTitle;
    private String questionText;
    private Integer marks;
    private String explanation;
    private Difficulty difficulty;
    private QuestionType questionType;
    @Builder.Default
    private List<OptionResponse> options = new ArrayList<>();
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
