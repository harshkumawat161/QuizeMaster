package com.dailycodework.QuizeMaster.service;

import com.dailycodework.QuizeMaster.dto.LeaderboardEntryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.entity.LeaderboardType;

public interface LeaderboardService {

    PageResponse<LeaderboardEntryResponse> getLeaderboard(
            LeaderboardType type,
            Long categoryId,
            int page,
            int size
    );
}
