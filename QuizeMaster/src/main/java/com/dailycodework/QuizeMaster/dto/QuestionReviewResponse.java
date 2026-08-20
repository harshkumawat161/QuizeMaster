package com.dailycodework.QuizeMaster.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuestionReviewResponse {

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
    @Builder.Default
    private List<OptionReviewResponse> options = new ArrayList<>();
}
