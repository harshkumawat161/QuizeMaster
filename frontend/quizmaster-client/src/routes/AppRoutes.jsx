import React from "react";
import { Routes, Route, Navigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

// Route Guards & Layouts
import ProtectedRoute from "./ProtectedRoute";
import AdminRoute from "./AdminRoute";
import StudentRoute from "./StudentRoute";
import AdminLayout from "../components/layout/AdminLayout";
import StudentLayout from "../components/layout/StudentLayout";

// Auth Pages
import LoginPage from "../pages/auth/LoginPage";
import RegisterPage from "../pages/auth/RegisterPage";

// Admin Pages
import AdminDashboardPage from "../pages/admin/AdminDashboardPage";
import AdminUsersPage from "../pages/admin/AdminUsersPage";
import AdminUserDetailPage from "../pages/admin/AdminUserDetailPage";
import AdminCategoriesPage from "../pages/admin/AdminCategoriesPage";
import AdminQuizzesPage from "../pages/admin/AdminQuizzesPage";
import AdminQuizFormPage from "../pages/admin/AdminQuizFormPage";
import AdminQuestionsPage from "../pages/admin/AdminQuestionsPage";
import AdminAnalyticsPage from "../pages/admin/AdminAnalyticsPage";
import AdminLeaderboardPage from "../pages/admin/AdminLeaderboardPage";

// Student Pages
import StudentDashboardPage from "../pages/student/StudentDashboardPage";
import StudentQuizzesPage from "../pages/student/StudentQuizzesPage";
import StudentQuizDetailPage from "../pages/student/StudentQuizDetailPage";
import StudentQuizAttemptPage from "../pages/student/StudentQuizAttemptPage";
import StudentResultPage from "../pages/student/StudentResultPage";
import StudentReviewPage from "../pages/student/StudentReviewPage";
import StudentAttemptsPage from "../pages/student/StudentAttemptsPage";
import StudentPerformancePage from "../pages/student/StudentPerformancePage";
import StudentLeaderboardPage from "../pages/student/StudentLeaderboardPage";
import StudentProfilePage from "../pages/student/StudentProfilePage";

const RootRedirect = () => {
  const { isAuthenticated, isAdmin, isStudent, loading } = useAuth();

  if (loading) return null;

  if (!isAuthenticated) {
    return <Navigate to="/login" replace />;
  }

  if (isAdmin) {
    return <Navigate to="/admin/dashboard" replace />;
  }

  if (isStudent) {
    return <Navigate to="/student/dashboard" replace />;
  }

  return <Navigate to="/login" replace />;
};

const AppRoutes = () => {
  return (
    <Routes>
      {/* Root Entry */}
      <Route path="/" element={<RootRedirect />} />

      {/* Public Auth Routes */}
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />

      {/* Admin Module Routes */}
      <Route
        path="/admin"
        element={
          <AdminRoute>
            <AdminLayout />
          </AdminRoute>
        }
      >
        <Route index element={<Navigate to="/admin/dashboard" replace />} />
        <Route path="dashboard" element={<AdminDashboardPage />} />
        <Route path="users" element={<AdminUsersPage />} />
        <Route path="users/:id" element={<AdminUserDetailPage />} />
        <Route path="categories" element={<AdminCategoriesPage />} />
        <Route path="quizzes" element={<AdminQuizzesPage />} />
        <Route path="quizzes/create" element={<AdminQuizFormPage />} />
        <Route path="quizzes/:id/edit" element={<AdminQuizFormPage />} />
        <Route path="quizzes/:id/questions" element={<AdminQuestionsPage />} />
        <Route path="analytics" element={<AdminAnalyticsPage />} />
        <Route path="leaderboard" element={<AdminLeaderboardPage />} />
      </Route>

      {/* Student Module Routes */}
      <Route
        path="/student"
        element={
          <StudentRoute>
            <StudentLayout />
          </StudentRoute>
        }
      >
        <Route index element={<Navigate to="/student/dashboard" replace />} />
        <Route path="dashboard" element={<StudentDashboardPage />} />
        <Route path="quizzes" element={<StudentQuizzesPage />} />
        <Route path="quizzes/:id" element={<StudentQuizDetailPage />} />
        <Route path="quiz/:attemptId" element={<StudentQuizAttemptPage />} />
        <Route path="results/:attemptId" element={<StudentResultPage />} />
        <Route path="results/:attemptId/review" element={<StudentReviewPage />} />
        <Route path="attempts" element={<StudentAttemptsPage />} />
        <Route path="performance" element={<StudentPerformancePage />} />
        <Route path="leaderboard" element={<StudentLeaderboardPage />} />
        <Route path="profile" element={<StudentProfilePage />} />
      </Route>

      {/* Fallback Catch-All */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
};

export default AppRoutes;
