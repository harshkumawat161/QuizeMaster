package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.AuthResponse;
import com.dailycodework.QuizeMaster.dto.LoginRequest;
import com.dailycodework.QuizeMaster.dto.RegisterRequest;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.DuplicateResourceException;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.security.JwtService;
import com.dailycodework.QuizeMaster.service.impl.AuthenticationServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationServiceImpl authenticationService;

    @Test
    @DisplayName("Register User - Success with default role STUDENT and BCrypt encoded password")
    void testRegister_Success() {
        RegisterRequest request = RegisterRequest.builder()
                .name("Alex Student")
                .email("alex@example.com")
                .password("plainpassword")
                .build();

        User savedUser = User.builder()
                .id(1L)
                .name("Alex Student")
                .email("alex@example.com")
                .password("encoded_bcrypt_hash")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(false);
        when(passwordEncoder.encode("plainpassword")).thenReturn("encoded_bcrypt_hash");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(jwtService.generateToken(savedUser)).thenReturn("generated-jwt-token");

        AuthResponse response = authenticationService.register(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("alex@example.com", response.getEmail());
        assertEquals(Role.STUDENT, response.getRole());
        assertEquals("generated-jwt-token", response.getToken());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    @DisplayName("Register User - Duplicate Email Throws DuplicateResourceException")
    void testRegister_DuplicateEmail() {
        RegisterRequest request = RegisterRequest.builder()
                .name("Alex Student")
                .email("alex@example.com")
                .password("plainpassword")
                .build();

        when(userRepository.existsByEmailIgnoreCase("alex@example.com")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> authenticationService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Login - Success with Valid Credentials")
    void testLogin_Success() {
        LoginRequest request = LoginRequest.builder()
                .email("alex@example.com")
                .password("correctpassword")
                .build();

        User user = User.builder()
                .id(1L)
                .name("Alex Student")
                .email("alex@example.com")
                .password("encoded_hash")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken(user)).thenReturn("jwt-token-123");

        AuthResponse response = authenticationService.login(request);

        assertNotNull(response);
        assertEquals("jwt-token-123", response.getToken());
        assertEquals(1L, response.getId());
        assertEquals(Role.STUDENT, response.getRole());
    }

    @Test
    @DisplayName("Login - Bad Credentials Throws BadCredentialsException")
    void testLogin_BadCredentials() {
        LoginRequest request = LoginRequest.builder()
                .email("alex@example.com")
                .password("wrongpassword")
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(BadCredentialsException.class, () -> authenticationService.login(request));
        verify(jwtService, never()).generateToken(any(User.class));
    }

    @Test
    @DisplayName("Login - Inactive Account Throws BadRequestException")
    void testLogin_InactiveAccount() {
        LoginRequest request = LoginRequest.builder()
                .email("inactive@example.com")
                .password("password")
                .build();

        User inactiveUser = User.builder()
                .id(2L)
                .email("inactive@example.com")
                .status(UserStatus.INACTIVE)
                .build();

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(null);
        when(userRepository.findByEmailIgnoreCase("inactive@example.com")).thenReturn(Optional.of(inactiveUser));

        assertThrows(BadRequestException.class, () -> authenticationService.login(request));
    }
}
