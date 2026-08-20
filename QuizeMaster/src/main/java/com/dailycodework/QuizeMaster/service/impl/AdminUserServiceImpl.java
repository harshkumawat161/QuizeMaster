package com.dailycodework.QuizeMaster.service.impl;

import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizAttemptResponse;
import com.dailycodework.QuizeMaster.dto.UserPerformanceResponse;
import com.dailycodework.QuizeMaster.dto.UserResponse;
import com.dailycodework.QuizeMaster.entity.AttemptStatus;
import com.dailycodework.QuizeMaster.entity.QuizAttempt;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.User;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.exception.BadRequestException;
import com.dailycodework.QuizeMaster.exception.ResourceNotFoundException;
import com.dailycodework.QuizeMaster.repository.QuizAttemptRepository;
import com.dailycodework.QuizeMaster.repository.UserRepository;
import com.dailycodework.QuizeMaster.repository.UserSpecification;
import com.dailycodework.QuizeMaster.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final QuizAttemptRepository quizAttemptRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAllUsers(
            int page,
            int size,
            String sortBy,
            String sortDir,
            Role role,
            UserStatus status,
            String search) {

        Sort sort = sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<User> spec = UserSpecification.filterUsers(role, status, search);

        Page<User> userPage = userRepository.findAll(spec, pageable);
        return PageResponse.of(userPage.map(this::mapToResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Long id, UserStatus status) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Safeguard: Prevent deactivating the only remaining active admin
        if (user.getRole() == Role.ADMIN && user.getStatus() == UserStatus.ACTIVE && status == UserStatus.INACTIVE) {
            long activeAdminCount = userRepository.countByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE);
            if (activeAdminCount <= 1) {
                throw new BadRequestException("Cannot deactivate the only remaining active admin in the system.");
            }
        }

        user.setStatus(status);
        User savedUser = userRepository.save(user);
        return mapToResponse(savedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        // Safeguard: Prevent deleting the only remaining active admin
        if (user.getRole() == Role.ADMIN && user.getStatus() == UserStatus.ACTIVE) {
            long activeAdminCount = userRepository.countByRoleAndStatus(Role.ADMIN, UserStatus.ACTIVE);
            if (activeAdminCount <= 1) {
                throw new BadRequestException("Cannot delete the only remaining active admin in the system.");
            }
        }

        userRepository.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizAttemptResponse> getUserAttempts(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        List<QuizAttempt> attempts = quizAttemptRepository.findByUserIdOrderByStartedAtDesc(user.getId());
        return attempts.stream().map(att -> QuizAttemptResponse.builder()
                .attemptId(att.getId())
                .quizId(att.getQuiz() != null ? att.getQuiz().getId() : null)
                .quizTitle(att.getQuiz() != null ? att.getQuiz().getTitle() : null)
                .score(att.getScore())
                .totalMarks(att.getTotalMarks())
                .percentage(att.getPercentage())
                .passed(att.getPassed())
                .attemptedAt(att.getStartedAt())
                .build()).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserPerformanceResponse getUserPerformance(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        List<QuizAttempt> attempts = quizAttemptRepository.findByUserIdOrderByStartedAtDesc(user.getId());

        int totalAttempted = attempts.size();
        int totalPassed = (int) attempts.stream().filter(att -> Boolean.TRUE.equals(att.getPassed())).count();

        double averagePercentage = totalAttempted > 0
                ? attempts.stream().mapToDouble(QuizAttempt::getPercentage).average().orElse(0.0)
                : 0.0;
        averagePercentage = Math.round(averagePercentage * 100.0) / 100.0;

        double highestPercentage = totalAttempted > 0
                ? attempts.stream().mapToDouble(QuizAttempt::getPercentage).max().orElse(0.0)
                : 0.0;
        highestPercentage = Math.round(highestPercentage * 100.0) / 100.0;

        return UserPerformanceResponse.builder()
                .userId(user.getId())
                .userName(user.getName())
                .userEmail(user.getEmail())
                .totalQuizzesAttempted(totalAttempted)
                .totalQuizzesPassed(totalPassed)
                .averageScorePercentage(averagePercentage)
                .highestScorePercentage(highestPercentage)
                .build();
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
