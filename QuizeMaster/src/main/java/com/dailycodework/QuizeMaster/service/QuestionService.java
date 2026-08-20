package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.QuestionCreateRequest;
import com.dailycodework.QuizeMaster.dto.QuestionResponse;
import com.dailycodework.QuizeMaster.dto.QuestionUpdateRequest;

import java.util.List;

public interface QuestionService {

    QuestionResponse addQuestionToQuiz(Long quizId, QuestionCreateRequest request);

    List<QuestionResponse> getQuestionsByQuizId(Long quizId);

    QuestionResponse getQuestionById(Long id);

    QuestionResponse updateQuestion(Long id, QuestionUpdateRequest request);

    void deleteQuestion(Long id);
}
