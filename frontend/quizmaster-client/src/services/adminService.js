import api from "./api";

export const adminService = {
  // Analytics & Dashboard
  async getDashboard() {
    const response = await api.get("/api/admin/dashboard");
    return response.data;
  },

  async getAnalytics() {
    const response = await api.get("/api/admin/analytics");
    return response.data;
  },

  // User Management
  async getUsers(params) {
    const response = await api.get("/api/admin/users", { params });
    return response.data;
  },

  async getUserById(id) {
    const response = await api.get(`/api/admin/users/${id}`);
    return response.data;
  },

  async getUserAttempts(id) {
    const response = await api.get(`/api/admin/users/${id}/attempts`);
    return response.data;
  },

  async getUserPerformance(id) {
    const response = await api.get(`/api/admin/users/${id}/performance`);
    return response.data;
  },

  async updateUserStatus(id, status) {
    const response = await api.patch(`/api/admin/users/${id}/status`, { status });
    return response.data;
  },

  async deleteUser(id) {
    const response = await api.delete(`/api/admin/users/${id}`);
    return response.data;
  },

  // Category Management
  async getCategories(params) {
    const response = await api.get("/api/admin/categories", { params });
    return response.data;
  },

  async getAllCategoriesList() {
    const response = await api.get("/api/admin/categories/all");
    return response.data;
  },

  async getCategoryById(id) {
    const response = await api.get(`/api/admin/categories/${id}`);
    return response.data;
  },

  async createCategory(data) {
    const response = await api.post("/api/admin/categories", data);
    return response.data;
  },

  async updateCategory(id, data) {
    const response = await api.put(`/api/admin/categories/${id}`, data);
    return response.data;
  },

  async deleteCategory(id) {
    const response = await api.delete(`/api/admin/categories/${id}`);
    return response.data;
  },

  async getCategoryQuizzes(id) {
    const response = await api.get(`/api/admin/categories/${id}/quizzes`);
    return response.data;
  },

  // Quiz Management
  async getQuizzes(params) {
    const response = await api.get("/api/admin/quizzes", { params });
    return response.data;
  },

  async getQuizById(id) {
    const response = await api.get(`/api/admin/quizzes/${id}`);
    return response.data;
  },

  async createQuiz(data) {
    const response = await api.post("/api/admin/quizzes", data);
    return response.data;
  },

  async updateQuiz(id, data) {
    const response = await api.put(`/api/admin/quizzes/${id}`, data);
    return response.data;
  },

  async deleteQuiz(id) {
    const response = await api.delete(`/api/admin/quizzes/${id}`);
    return response.data;
  },

  async publishQuiz(id) {
    const response = await api.patch(`/api/admin/quizzes/${id}/publish`);
    return response.data;
  },

  async unpublishQuiz(id) {
    const response = await api.patch(`/api/admin/quizzes/${id}/unpublish`);
    return response.data;
  },

  // Question Management
  async getQuestionsByQuizId(quizId) {
    const response = await api.get(`/api/admin/quizzes/${quizId}/questions`);
    return response.data;
  },

  async addQuestionToQuiz(quizId, data) {
    const response = await api.post(`/api/admin/quizzes/${quizId}/questions`, data);
    return response.data;
  },

  async getQuestionById(id) {
    const response = await api.get(`/api/admin/questions/${id}`);
    return response.data;
  },

  async updateQuestion(id, data) {
    const response = await api.put(`/api/admin/questions/${id}`, data);
    return response.data;
  },

  async deleteQuestion(id) {
    const response = await api.delete(`/api/admin/questions/${id}`);
    return response.data;
  },
};
