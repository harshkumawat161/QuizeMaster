import React, { createContext, useContext, useState, useEffect, useCallback } from "react";
import { authService } from "../services/authService";

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(null);
  const [token, setToken] = useState(null);
  const [loading, setLoading] = useState(true);

  // Initialize auth state from localStorage
  useEffect(() => {
    try {
      const storedToken = localStorage.getItem("quizmaster_token");
      const storedUser = localStorage.getItem("quizmaster_user");

      if (storedToken && storedUser) {
        setToken(storedToken);
        setUser(JSON.parse(storedUser));
      }
    } catch (err) {
      console.error("Failed to parse stored authentication:", err);
      localStorage.removeItem("quizmaster_token");
      localStorage.removeItem("quizmaster_user");
    } finally {
      setLoading(false);
    }
  }, []);

  // Listen for auth expiration events triggered by api interceptor
  useEffect(() => {
    const handleExpired = () => {
      setToken(null);
      setUser(null);
    };

    window.addEventListener("quizmaster_auth_expired", handleExpired);
    return () => window.removeEventListener("quizmaster_auth_expired", handleExpired);
  }, []);

  const login = async (credentials) => {
    const data = await authService.login(credentials);
    const authToken = data.token;
    const authUser = {
      id: data.id,
      name: data.name,
      email: data.email,
      role: data.role,
      status: data.status,
    };

    localStorage.setItem("quizmaster_token", authToken);
    localStorage.setItem("quizmaster_user", JSON.stringify(authUser));

    setToken(authToken);
    setUser(authUser);

    return authUser;
  };

  const register = async (formData) => {
    const data = await authService.register(formData);
    const authToken = data.token;
    const authUser = {
      id: data.id,
      name: data.name,
      email: data.email,
      role: data.role,
      status: data.status,
    };

    localStorage.setItem("quizmaster_token", authToken);
    localStorage.setItem("quizmaster_user", JSON.stringify(authUser));

    setToken(authToken);
    setUser(authUser);

    return authUser;
  };

  const logout = useCallback(() => {
    localStorage.removeItem("quizmaster_token");
    localStorage.removeItem("quizmaster_user");
    setToken(null);
    setUser(null);
  }, []);

  const isAuthenticated = !!token && !!user;
  const isAdmin = user?.role === "ADMIN";
  const isStudent = user?.role === "STUDENT";

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isAuthenticated,
        isAdmin,
        isStudent,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
};
