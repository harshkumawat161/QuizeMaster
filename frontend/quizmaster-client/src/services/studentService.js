import api from "./api";

export const studentService = {
  // Discovery
  async getPublishedQuizzes(params) {
    const response = await api.get("/api/student/quizzes", { params });
    return response.data;
  },

  async getPublishedQuizById(id) {
    const response = await api.get(`/api/student/quizzes/${id}`);
    return response.data;
  },

  // Attempt Engine
  async startQuiz(quizId) {
    const response = await api.post("/api/student/attempts/start", { quizId });
    return response.data;
  },

  async getAttemptById(attemptId) {
    const response = await api.get(`/api/student/attempts/${attemptId}`);
    return response.data;
  },

  async getMyAttempts() {
    const response = await api.get("/api/student/attempts/my");
    return response.data;
  },

  async submitQuiz(attemptId, answers) {
    const response = await api.post(`/api/student/attempts/${attemptId}/submit`, { answers });
    return response.data;
  },

  // Results & Review
  async getResult(attemptId) {
    const response = await api.get(`/api/student/results/${attemptId}`);
    return response.data;
  },

  async getReview(attemptId) {
    const response = await api.get(`/api/student/results/${attemptId}/review`);
    return response.data;
  },

  // Dashboard & Performance
  async getDashboard() {
    const response = await api.get("/api/student/dashboard");
    return response.data;
  },

  async getPerformance() {
    const response = await api.get("/api/student/performance");
    return response.data;
  },
};
