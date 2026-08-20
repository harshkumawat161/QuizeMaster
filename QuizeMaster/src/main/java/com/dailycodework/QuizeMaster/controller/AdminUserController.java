package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.dto.QuizAttemptResponse;
import com.dailycodework.QuizeMaster.dto.UserPerformanceResponse;
import com.dailycodework.QuizeMaster.dto.UserResponse;
import com.dailycodework.QuizeMaster.dto.UserStatusUpdateRequest;
import com.dailycodework.QuizeMaster.entity.Role;
import com.dailycodework.QuizeMaster.entity.UserStatus;
import com.dailycodework.QuizeMaster.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - User Management", description = "Student and administrator account management (Requires ADMIN role)")
@SecurityRequirement(name = "bearerAuth")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "Get All Users (Paginated & Filtered)", description = "Retrieves paginated user accounts with role, status, and search filters.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) String search) {

        PageResponse<UserResponse> users = adminUserService.getAllUsers(
                page, size, sortBy, sortDir, role, status, search);
        return ResponseEntity.ok(ApiResponse.success(users, "Users retrieved successfully"));
    }

    @Operation(summary = "Get User By ID", description = "Retrieves user details without exposing passwords or sensitive fields.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User profile found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        UserResponse user = adminUserService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(user, "User retrieved successfully"));
    }

    @Operation(summary = "Get User Quiz Attempt History", description = "Retrieves full attempt history for a specific student.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Attempt history retrieved"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}/attempts")
    public ResponseEntity<ApiResponse<List<QuizAttemptResponse>>> getUserAttempts(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        List<QuizAttemptResponse> attempts = adminUserService.getUserAttempts(id);
        return ResponseEntity.ok(ApiResponse.success(attempts, "User quiz attempts retrieved successfully"));
    }

    @Operation(summary = "Get User Performance Metrics", description = "Calculates total quizzes, passes, fails, and average score for a student.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Performance metrics calculated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @GetMapping("/{id}/performance")
    public ResponseEntity<ApiResponse<UserPerformanceResponse>> getUserPerformance(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        UserPerformanceResponse performance = adminUserService.getUserPerformance(id);
        return ResponseEntity.ok(ApiResponse.success(performance, "User performance retrieved successfully"));
    }

    @Operation(summary = "Update User Account Status", description = "Activates or deactivates a user account. Safely prevents deactivating the last remaining active admin.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Account status updated"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cannot deactivate the only active admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @Parameter(description = "User ID", required = true) @PathVariable Long id,
            @Valid @RequestBody UserStatusUpdateRequest request) {
        UserResponse updatedUser = adminUserService.updateUserStatus(id, request.getStatus());
        return ResponseEntity.ok(ApiResponse.success(updatedUser, "User status updated successfully"));
    }

    @Operation(summary = "Delete User", description = "Deletes a user account. Prevents deleting the last remaining active admin.")
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "User deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Cannot delete the only active admin"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "User not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @Parameter(description = "User ID", required = true) @PathVariable Long id) {
        adminUserService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }
}
