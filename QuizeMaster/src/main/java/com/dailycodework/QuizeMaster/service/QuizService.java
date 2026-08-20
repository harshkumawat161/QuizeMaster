package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuizResponse;
import com.dailycodework.QuizeMaster.dto.QuizUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Difficulty;
import com.dailycodework.QuizeMaster.entity.QuizStatus;

public interface QuizService {

    QuizResponse createQuiz(QuizCreateRequest request);

    PageResponse<QuizResponse> getAllQuizzes(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Long categoryId,
            Difficulty difficulty,
            QuizStatus status,
            String search
    );

    QuizResponse getQuizById(Long id);

    QuizResponse updateQuiz(Long id, QuizUpdateRequest request);

    void deleteQuiz(Long id);

    QuizResponse publishQuiz(Long id);

    QuizResponse unpublishQuiz(Long id);
}
