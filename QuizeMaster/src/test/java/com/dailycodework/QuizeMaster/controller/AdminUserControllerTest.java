package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.UserPerformanceResponse;
import com.dailycodework.QuizeMaster.dto.UserResponse;
import com.dailycodework.QuizeMaster.dto.UserStatusUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.AdminUserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AdminUserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AdminUserService adminUserService;

    @InjectMocks
    private AdminUserController adminUserController;

    private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(adminUserController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/admin/users - Returns Paginated List of Users (200 OK)")
    void testGetAllUsers_Success() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(1L)
                .name("Student User")
                .email("student@example.com")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .createdAt(LocalDateTime.now())
                .build();

        PageResponse<UserResponse> pageResponse = PageResponse.<UserResponse>builder()
                .content(List.of(user))
                .pageNumber(0)
                .pageSize(10)
                .totalElements(1)
                .totalPages(1)
                .isLast(true)
                .build();

        when(adminUserService.getAllUsers(eq(0), eq(10), eq("id"), eq("asc"), isNull(), isNull(), isNull()))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/admin/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].email").value("student@example.com"));

        verify(adminUserService, times(1))
                .getAllUsers(eq(0), eq(10), eq("id"), eq("asc"), isNull(), isNull(), isNull());
    }

    @Test
    @DisplayName("GET /api/admin/users/{id} - Get User by ID (200 OK)")
    void testGetUserById_Success() throws Exception {
        UserResponse user = UserResponse.builder()
                .id(5L)
                .name("Alex")
                .email("alex@example.com")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(adminUserService.getUserById(5L)).thenReturn(user);

        mockMvc.perform(get("/api/admin/users/{id}", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id").value(5))
                .andExpect(jsonPath("$.data.name").value("Alex"));
    }

    @Test
    @DisplayName("PATCH /api/admin/users/{id}/status - Update User Status (200 OK)")
    void testUpdateUserStatus_Success() throws Exception {
        UserStatusUpdateRequest request = UserStatusUpdateRequest.builder()
                .status(UserStatus.INACTIVE)
                .build();

        UserResponse user = UserResponse.builder()
                .id(5L)
                .name("Alex")
                .email("alex@example.com")
                .role(Role.STUDENT)
                .status(UserStatus.INACTIVE)
                .build();

        when(adminUserService.updateUserStatus(5L, UserStatus.INACTIVE)).thenReturn(user);

        mockMvc.perform(patch("/api/admin/users/{id}/status", 5L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("INACTIVE"));
    }

    @Test
    @DisplayName("GET /api/admin/users/{id}/performance - Get User Performance (200 OK)")
    void testGetUserPerformance_Success() throws Exception {
        UserPerformanceResponse performance = UserPerformanceResponse.builder()
                .userId(5L)
                .userName("Alex")
                .userEmail("alex@example.com")
                .totalQuizzesAttempted(4)
                .totalQuizzesPassed(3)
                .averageScorePercentage(82.5)
                .highestScorePercentage(95.0)
                .build();

        when(adminUserService.getUserPerformance(5L)).thenReturn(performance);

        mockMvc.perform(get("/api/admin/users/{id}/performance", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.totalQuizzesAttempted").value(4))
                .andExpect(jsonPath("$.data.averageScorePercentage").value(82.5));
    }

    @Test
    @DisplayName("DELETE /api/admin/users/{id} - Delete User (200 OK)")
    void testDeleteUser_Success() throws Exception {
        doNothing().when(adminUserService).deleteUser(5L);

        mockMvc.perform(delete("/api/admin/users/{id}", 5L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("User deleted successfully"));

        verify(adminUserService, times(1)).deleteUser(5L);
    }
}
