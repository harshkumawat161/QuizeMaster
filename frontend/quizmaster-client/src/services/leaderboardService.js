import api from "./api";

export const leaderboardService = {
  async getLeaderboard(params) {
    const response = await api.get("/api/leaderboard", { params });
    return response.data;
  },
};
