package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizDetailResponse;
import com.dailycodework.QuizeMaster.dto.StudentQuizSummaryResponse;
import com.dailycodework.QuizeMaster.entity.Difficulty;

public interface StudentQuizService {

    PageResponse<StudentQuizSummaryResponse> getPublishedQuizzes(
            String studentEmail,
            int page,
            int size,
            String sortBy,
            String sortDir,
            Long categoryId,
            Difficulty difficulty,
            Integer maxDuration,
            String search
    );

    StudentQuizDetailResponse getPublishedQuizById(String studentEmail, Long quizId);
}
