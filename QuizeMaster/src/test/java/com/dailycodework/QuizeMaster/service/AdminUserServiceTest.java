package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.UserPerformanceResponse;
import com.dailycodework.QuizeMaster.dto.UserResponse;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.service.impl.AdminUserServiceImpl;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private QuizAttemptRepository quizAttemptRepository;

    @InjectMocks
    private AdminUserServiceImpl adminUserService;

    @Test
    @DisplayName("Get All Users - Dynamic Filter and Pagination")
    void testGetAllUsers_Success() {
        User user = User.builder()
                .id(1L)
                .name("Alex Student")
                .email("alex@example.com")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        Page<User> userPage = new PageImpl<>(List.of(user));
        when(userRepository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(userPage);

        PageResponse<UserResponse> result = adminUserService.getAllUsers(
                0, 10, "id", "asc", Role.STUDENT, UserStatus.ACTIVE, "alex");

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("Alex Student", result.getContent().get(0).getName());
    }

    @Test
    @DisplayName("Get User By ID - Success")
    void testGetUserById_Success() {
        User user = User.builder()
                .id(2L)
                .name("Bob")
                .email("bob@example.com")
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));

        UserResponse response = adminUserService.getUserById(2L);

        assertNotNull(response);
        assertEquals(2L, response.getId());
        assertEquals("bob@example.com", response.getEmail());
    }

    @Test
    @DisplayName("Get User By ID - Not Found")
    void testGetUserById_NotFound() {
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> adminUserService.getUserById(999L));
    }

    @Test
    @DisplayName("Update User Status - Success for Student")
    void testUpdateUserStatus_Success() {
        User user = User.builder()
                .id(2L)
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        UserResponse response = adminUserService.updateUserStatus(2L, UserStatus.INACTIVE);

        assertNotNull(response);
        assertEquals(UserStatus.INACTIVE, user.getStatus());
        verify(userRepository, times(1)).save(user);
    }

    @Test
    @DisplayName("Update User Status - Deactivating only active admin throws BadRequestException")
    void testUpdateUserStatus_DeactivateOnlyAdmin() {
        User admin = User.builder()
                .id(1L)
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE)).thenReturn(1L);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> adminUserService.updateUserStatus(1L, UserStatus.INACTIVE));

        assertTrue(ex.getMessage().contains("only remaining active admin"));
        verify(userRepository, never()).save(admin);
    }

    @Test
    @DisplayName("Delete User - Success for Student")
    void testDeleteUser_Success() {
        User user = User.builder()
                .id(2L)
                .role(Role.STUDENT)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(2L)).thenReturn(Optional.of(user));
        doNothing().when(userRepository).delete(user);

        adminUserService.deleteUser(2L);

        verify(userRepository, times(1)).delete(user);
    }

    @Test
    @DisplayName("Delete User - Deleting only active admin throws BadRequestException")
    void testDeleteUser_DeleteOnlyAdmin() {
        User admin = User.builder()
                .id(1L)
                .role(Role.ADMIN)
                .status(UserStatus.ACTIVE)
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(admin));
        when(userRepository.countByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE)).thenReturn(1L);

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> adminUserService.deleteUser(1L));

        assertTrue(ex.getMessage().contains("only remaining active admin"));
        verify(userRepository, never()).delete(admin);
    }

    @Test
    @DisplayName("Get User Performance - Returns user summary")
    void testGetUserPerformance_Success() {
        User user = User.builder()
                .id(3L)
                .name("Charlie")
                .email("charlie@example.com")
                .build();

        when(userRepository.findById(3L)).thenReturn(Optional.of(user));
        when(quizAttemptRepository.findByUserIdOrderByStartedAtDesc(3L)).thenReturn(List.of());

        UserPerformanceResponse performance = adminUserService.getUserPerformance(3L);

        assertNotNull(performance);
        assertEquals(3L, performance.getUserId());
        assertEquals("Charlie", performance.getUserName());
    }
}
