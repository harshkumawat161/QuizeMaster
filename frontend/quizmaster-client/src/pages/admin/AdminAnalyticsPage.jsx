import React, { useEffect, useState } from "react";
import {
  BarChart,
  Bar,
  LineChart,
  Line,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import { TrendingUp, Award, Users, BarChart3 } from "lucide-react";
import { adminService } from "../../services/adminService";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import StatCard from "../../components/common/StatCard";

const AdminAnalyticsPage = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchAnalytics = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await adminService.getAnalytics();
      setData(response);
    } catch (err) {
      setError(err.message || "Failed to load detailed analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAnalytics();
  }, []);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Generating deep platform analytics..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchAnalytics} />;
  }

  if (!data) return null;

  const registrationList = data.studentRegistrationTrend || data.registrationTrend || [];
  const attemptList = data.quizAttemptsTrend || data.attemptTrend || [];
  const popularQuizList = data.mostPopularQuizzes || data.popularQuizzes || [];
  const popularCategoryList = data.mostPopularCategories || data.popularCategories || [];

  return (
    <div className="space-y-8 pb-12">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Deep Platform Analytics
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          System performance metrics, category distributions, attempt volume timelines, and pass statistics.
        </p>
      </div>

      {/* Top Level Summary Cards */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <StatCard
          title="Student Registration Rate"
          value={data.totalStudents || 0}
          subtitle={`${data.activeStudents || 0} active students`}
          icon={<Users className="w-6 h-6" />}
          color="brand"
        />
        <StatCard
          title="Total Attempts"
          value={data.totalAttempts || 0}
          subtitle={`Across ${data.publishedQuizzes || 0} published quizzes`}
          icon={<Award className="w-6 h-6" />}
          color="blue"
        />
        <StatCard
          title="Average Student Score"
          value={`${data.averageScore ? data.averageScore.toFixed(1) : 0}%`}
          subtitle="System-wide average score"
          icon={<TrendingUp className="w-6 h-6" />}
          color="purple"
        />
        <StatCard
          title="Pass Percentage"
          value={`${data.passPercentage ? data.passPercentage.toFixed(1) : 0}%`}
          subtitle={`${data.totalPassed || 0} passed, ${data.totalFailed || 0} failed`}
          icon={<BarChart3 className="w-6 h-6" />}
          color="emerald"
        />
      </div>

      {/* Charts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Registration Growth */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Student Sign-Up Velocity</h3>
          <p className="text-xs text-surface-500 mb-4">Historical student account registrations</p>
          <div className="h-64 w-full">
            {registrationList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={registrationList}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} />
                  <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                  />
                  <Area type="monotone" dataKey="count" name="New Students" stroke="#6366f1" fill="#6366f1" fillOpacity={0.2} />
                </AreaChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No trend history recorded
              </div>
            )}
          </div>
        </div>

        {/* Attempt Trends */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Quiz Attempt Trends</h3>
          <p className="text-xs text-surface-500 mb-4">Volume of student submissions over time</p>
          <div className="h-64 w-full">
            {attemptList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={attemptList}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} />
                  <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                  />
                  <Line type="monotone" dataKey="count" name="Attempts" stroke="#3b82f6" strokeWidth={2.5} dot={{ r: 4 }} />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No attempt history recorded
              </div>
            )}
          </div>
        </div>

        {/* Most Popular Quizzes */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Popular Quizzes by Volume</h3>
          <p className="text-xs text-surface-500 mb-4">Quizzes with the highest student participation</p>
          <div className="h-64 w-full">
            {popularQuizList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={popularQuizList}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis
                    dataKey="quizTitle"
                    stroke="#94a3b8"
                    fontSize={11}
                    tickFormatter={(v) => (v && v.length > 12 ? `${v.substring(0, 12)}...` : v || "")}
                  />
                  <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                  />
                  <Bar dataKey="attemptCount" name="Total Attempts" fill="#6366f1" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No quiz metrics recorded
              </div>
            )}
          </div>
        </div>

        {/* Popular Categories */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Popular Categories</h3>
          <p className="text-xs text-surface-500 mb-4">Subject areas ranked by assessment engagement</p>
          <div className="h-64 w-full">
            {popularCategoryList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={popularCategoryList}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="categoryName" stroke="#94a3b8" fontSize={11} />
                  <YAxis stroke="#94a3b8" fontSize={12} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                  />
                  <Bar dataKey="attemptCount" name="Total Attempts" fill="#8b5cf6" radius={[8, 8, 0, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No category metrics recorded
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminAnalyticsPage;
