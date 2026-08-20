package com.dailycodework.QuizeMaster.controller;

import com.dailycodework.QuizeMaster.dto.LeaderboardEntryResponse;
import com.dailycodework.QuizeMaster.dto.PageResponse;
import com.dailycodework.QuizeMaster.entity.LeaderboardType;
import com.dailycodework.QuizeMaster.exception.GlobalExceptionHandler;
import com.dailycodework.QuizeMaster.service.LeaderboardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class LeaderboardControllerTest {

    private MockMvc mockMvc;

    @Mock
    private LeaderboardService leaderboardService;

    @InjectMocks
    private LeaderboardController leaderboardController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(leaderboardController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("GET /api/leaderboard - Retrieve Leaderboard List (200 OK)")
    void testGetLeaderboard_Success() throws Exception {
        LeaderboardEntryResponse entry1 = LeaderboardEntryResponse.builder()
                .rank(1)
                .userId(10L)
                .studentName("Alice")
                .averageScore(95.0)
                .quizzesCompleted(5L)
                .build();

        LeaderboardEntryResponse entry2 = LeaderboardEntryResponse.builder()
                .rank(2)
                .userId(20L)
                .studentName("Bob")
                .averageScore(90.0)
                .quizzesCompleted(4L)
                .build();

        PageResponse<LeaderboardEntryResponse> pageResponse = PageResponse.of(
                new org.springframework.data.domain.PageImpl<>(List.of(entry1, entry2))
        );

        when(leaderboardService.getLeaderboard(LeaderboardType.OVERALL, null, 0, 10))
                .thenReturn(pageResponse);

        mockMvc.perform(get("/api/leaderboard")
                        .param("type", "OVERALL")
                        .param("page", "0")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.content", hasSize(2)))
                .andExpect(jsonPath("$.data.content[0].rank").value(1))
                .andExpect(jsonPath("$.data.content[0].studentName").value("Alice"))
                .andExpect(jsonPath("$.data.content[0].averageScore").value(95.0))
                .andExpect(jsonPath("$.data.content[1].rank").value(2));

        verify(leaderboardService, times(1))
                .getLeaderboard(LeaderboardType.OVERALL, null, 0, 10);
    }
}
