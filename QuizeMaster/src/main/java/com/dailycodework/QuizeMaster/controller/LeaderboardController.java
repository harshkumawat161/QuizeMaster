package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.ApiResponse;
import com.dailycodework.QuizeMaster.dto.LeaderboardEntryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.entity.LeaderboardType;
import com.dailycodework.QuizeMaster.service.LeaderboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('STUDENT', 'ADMIN')")
@Tag(name = "Leaderboard", description = "Dynamic competitive leaderboards supporting Overall, Weekly, Monthly, and Category scopes")
@SecurityRequirement(name = "bearerAuth")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @Operation(summary = "Get Ranked Leaderboard", description = "Retrieves ranked student entries. Primary ranking is by average percentage score descending, with total quizzes completed as tie-breaker.")
    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<LeaderboardEntryResponse>>> getLeaderboard(
            @RequestParam(defaultValue = "OVERALL") LeaderboardType type,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageResponse<LeaderboardEntryResponse> leaderboard = leaderboardService.getLeaderboard(type, categoryId, page, size);

        return ResponseEntity.ok(ApiResponse.success(leaderboard, "Leaderboard retrieved successfully"));
    }
}
