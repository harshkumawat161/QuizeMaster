package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.AuthResponse;
import com.dailycodework.QuizeMaster.dto.LoginRequest;
import com.dailycodework.QuizeMaster.dto.RegisterRequest;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.DuplicateResourceException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.security.JwtService;
import com.dailycodework.QuizeMaster.service.AuthenticationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(trimmedEmail)) {
            throw new DuplicateResourceException("User already exists with email: " + trimmedEmail);
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(trimmedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.STUDENT) // Always STUDENT on public registration
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);
        String token = jwtService.generateToken(savedUser);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .id(savedUser.getId())
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole())
                .status(savedUser.getStatus())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String trimmedEmail = request.getEmail().trim().toLowerCase();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(trimmedEmail, request.getPassword())
        );

        User user = userRepository.findByEmailIgnoreCase(trimmedEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", trimmedEmail));

        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BadRequestException("Your account is not active. Please contact support.");
        }

        String token = jwtService.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .build();
    }
}
