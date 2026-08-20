import axios from "axios";

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080";

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

// Request Interceptor: Attach JWT token to outgoing requests
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("quizmaster_token");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response Interceptor: Handle errors & 401/403 session expiration
api.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    const status = error.response?.status;
    const data = error.response?.data;

    let errorMessage = "An unexpected error occurred. Please try again.";

    if (data?.message) {
      errorMessage = data.message;
    } else if (data?.errors && Array.isArray(data.errors) && data.errors.length > 0) {
      errorMessage = data.errors[0];
    } else if (data?.validationErrors) {
      const firstKey = Object.keys(data.validationErrors)[0];
      if (firstKey) {
        errorMessage = data.validationErrors[firstKey];
      }
    } else if (error.message === "Network Error") {
      errorMessage = "Unable to connect to the QuizMaster server. Please ensure the backend is running.";
    }

    // Handle token expiration or unauthorized access
    if (status === 401) {
      const currentToken = localStorage.getItem("quizmaster_token");
      if (currentToken) {
        localStorage.removeItem("quizmaster_token");
        localStorage.removeItem("quizmaster_user");
        window.dispatchEvent(new Event("quizmaster_auth_expired"));
      }
    }

    const enhancedError = new Error(errorMessage);
    enhancedError.status = status;
    enhancedError.details = data;
    enhancedError.validationErrors = data?.validationErrors || {};

    return Promise.reject(enhancedError);
  }
);

export default api;
