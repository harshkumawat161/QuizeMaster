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
public class ResultReviewResponse {

    private ResultSummaryResponse summary;
    @Builder.Default
    private List<QuestionReviewResponse> questions = new ArrayList<>();
}
