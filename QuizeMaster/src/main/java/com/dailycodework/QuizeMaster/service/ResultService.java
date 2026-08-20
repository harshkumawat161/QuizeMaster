package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.ResultReviewResponse;
import com.dailycodework.QuizeMaster.dto.ResultSummaryResponse;

public interface ResultService {

    ResultSummaryResponse getStudentResult(String studentEmail, Long attemptId);

    ResultReviewResponse getStudentReview(String studentEmail, Long attemptId);

    ResultReviewResponse getAdminReview(Long attemptId);
}
