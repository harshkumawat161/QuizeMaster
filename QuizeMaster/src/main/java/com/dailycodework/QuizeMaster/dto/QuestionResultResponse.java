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
public class QuestionResultResponse {

    private Long questionId;
    private String questionText;
    private Integer marks;
    private Integer marksObtained;
    private Boolean isCorrect;
    private Long selectedOptionId;
    private String selectedOptionText;
    private Long correctOptionId;
    private String correctOptionText;
    private String explanation;
}
