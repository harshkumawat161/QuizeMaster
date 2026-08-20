package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizAttemptResponse;
import com.dailycodework.QuizeMaster.dto.UserPerformanceResponse;
import com.dailycodework.QuizeMaster.dto.UserResponse;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.UserStatus;

import java.util.List;

public interface AdminUserService {

    PageResponse<UserResponse> getAllUsers(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Role role,
            UserStatus status,
            String search
    );

    UserResponse getUserById(Long id);

    UserResponse updateUserStatus(Long id, UserStatus status);

    void deleteUser(Long id);

    List<QuizAttemptResponse> getUserAttempts(Long id);

    UserPerformanceResponse getUserPerformance(Long id);
}
