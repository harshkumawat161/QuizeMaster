package com.dailycodework.QuizeMaster.dto;

import com.dailycodework.QuizeMaster.entity.Difficulty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class QuizUpdateRequest {

    @NotBlank(message = "Quiz title is required")
    @Size(min = 3, max = 200, message = "Quiz title must be between 3 and 200 characters")
    private String title;

    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @NotNull(message = "Category ID is required")
    private Long categoryId;

    @NotNull(message = "Difficulty level is required")
    private Difficulty difficulty;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be greater than 0 minutes")
    private Integer duration;

    @NotNull(message = "Passing percentage is required")
    @DecimalMin(value = "0.0", message = "Passing percentage cannot be negative")
    @DecimalMax(value = "100.0", message = "Passing percentage cannot exceed 100")
    private Double passingPercentage;

    @NotNull(message = "Maximum attempts is required")
    @Min(value = 1, message = "Maximum attempts must be at least 1")
    private Integer maxAttempts;

    private String thumbnailUrl;
}
