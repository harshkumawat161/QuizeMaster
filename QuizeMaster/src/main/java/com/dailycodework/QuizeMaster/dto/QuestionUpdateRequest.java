package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuestionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class QuestionUpdateRequest {

    @NotBlank(message = "Question text is required")
    private String questionText;

    @NotNull(message = "Marks are required")
    @Min(value = 1, message = "Marks must be at least 1")
    private Integer marks;

    private String explanation;

    @NotNull(message = "Difficulty level is required")
    private Difficulty difficulty;

    @Builder.Default
    private QuestionType questionType = QuestionType.MULTIPLE_CHOICE;

    @NotEmpty(message = "Options are required")
    @Size(min = 2, message = "A question must have at least 2 options")
    @Valid
    @Builder.Default
    private List<OptionRequest> options = new ArrayList<>();
}
