package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.StudentPerformanceAnalyticsResponse;

public interface StudentPerformanceService {

    StudentPerformanceAnalyticsResponse getStudentPerformance(String studentEmail);
}
