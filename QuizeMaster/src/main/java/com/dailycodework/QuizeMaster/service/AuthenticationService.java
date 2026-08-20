package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.AuthResponse;
import com.dailycodework.QuizeMaster.dto.LoginRequest;
import com.dailycodework.QuizeMaster.dto.RegisterRequest;

public interface AuthenticationService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
}
