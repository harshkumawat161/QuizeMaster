package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.AttemptDetailResponse;
import com.dailycodework.QuizeMaster.dto.QuizResultResponse;
import com.dailycodework.QuizeMaster.dto.QuizStartRequest;
import com.dailycodework.QuizeMaster.dto.QuizStartResponse;
import com.dailycodework.QuizeMaster.dto.QuizSubmitRequest;
import com.dailycodework.QuizeMaster.dto.StudentAttemptSummaryResponse;

import java.util.List;

public interface QuizAttemptService {

    QuizStartResponse startQuiz(String studentEmail, QuizStartRequest request);

    AttemptDetailResponse getAttemptById(String studentEmail, Long attemptId);

    List<StudentAttemptSummaryResponse> getStudentAttempts(String studentEmail);

    QuizResultResponse submitQuiz(String studentEmail, Long attemptId, QuizSubmitRequest request);
}
