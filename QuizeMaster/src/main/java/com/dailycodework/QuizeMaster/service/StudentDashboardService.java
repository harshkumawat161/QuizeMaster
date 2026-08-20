package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.StudentDashboardResponse;

public interface StudentDashboardService {

    StudentDashboardResponse getStudentDashboard(String studentEmail);
}
