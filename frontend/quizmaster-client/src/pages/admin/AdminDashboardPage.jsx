import React, { useEffect, useState } from "react";
import {
  Users,
  BookOpen,
  Award,
  TrendingUp,
  Percent,
} from "lucide-react";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  BarChart,
  Bar,
  LineChart,
  Line,
  PieChart,
  Pie,
  Cell,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
} from "recharts";
import { adminService } from "../../services/adminService";
import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";

const PIE_COLORS = ["#10b981", "#ef4444"];

const AdminDashboardPage = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchDashboardData = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await adminService.getAnalytics();
      setData(response);
    } catch (err) {
      setError(err.message || "Failed to load dashboard metrics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboardData();
  }, []);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading platform analytics..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchDashboardData} />;
  }

  if (!data) return null;

  const passFailData = [
    { name: "Passed", value: data.totalPassed || 0 },
    { name: "Failed", value: data.totalFailed || 0 },
  ];

  const registrationList = data.studentRegistrationTrend || data.registrationTrend || [];
  const attemptList = data.quizAttemptsTrend || data.attemptTrend || [];
  const popularQuizList = data.mostPopularQuizzes || data.popularQuizzes || [];

  return (
    <div className="space-y-8 pb-12">
      {/* Page Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Administrator Overview
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          Real-time platform metrics, student growth, and assessment analytics.
        </p>
      </div>

      {/* Primary KPI Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <StatCard
          title="Total Students"
          value={data.totalStudents || 0}
          subtitle={`${data.activeStudents || 0} active, ${data.inactiveStudents || 0} inactive`}
          icon={<Users className="w-6 h-6" />}
          color="brand"
        />
        <StatCard
          title="Total Quizzes"
          value={data.totalQuizzes || 0}
          subtitle={`${data.publishedQuizzes || 0} published, ${data.draftQuizzes || 0} drafts`}
          icon={<BookOpen className="w-6 h-6" />}
          color="purple"
        />
        <StatCard
          title="Total Attempts"
          value={data.totalAttempts || 0}
          subtitle={`${data.totalQuestions || 0} total questions available`}
          icon={<Award className="w-6 h-6" />}
          color="blue"
        />
        <StatCard
          title="Pass Rate"
          value={`${data.passPercentage ? data.passPercentage.toFixed(1) : 0}%`}
          subtitle={`Avg score: ${data.averageScore ? data.averageScore.toFixed(1) : 0}%`}
          icon={<Percent className="w-6 h-6" />}
          color="emerald"
        />
      </div>

      {/* Charts Section 1: Growth & Attempt Timeline */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Student Registration Trends */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h3 className="text-base font-semibold text-surface-900">Student Growth</h3>
              <p className="text-xs text-surface-500">New student registrations over time</p>
            </div>
            <div className="p-2 rounded-xl bg-brand-50 text-brand-600">
              <TrendingUp className="w-4 h-4" />
            </div>
          </div>
          <div className="h-64 w-full">
            {registrationList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={registrationList}>
                  <defs>
                    <linearGradient id="studentGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#6366f1" stopOpacity={0.3} />
                      <stop offset="95%" stopColor="#6366f1" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} tickLine={false} />
                  <YAxis stroke="#94a3b8" fontSize={12} tickLine={false} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: "#1e293b",
                      borderRadius: "12px",
                      color: "#fff",
                      border: "none",
                    }}
                  />
                  <Area
                    type="monotone"
                    dataKey="count"
                    name="New Students"
                    stroke="#6366f1"
                    strokeWidth={2.5}
                    fillOpacity={1}
                    fill="url(#studentGrad)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No registration history available yet
              </div>
            )}
          </div>
        </div>

        {/* Quiz Attempts Over Time */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h3 className="text-base font-semibold text-surface-900">Attempt Volume</h3>
              <p className="text-xs text-surface-500">Daily completed quiz attempts</p>
            </div>
            <div className="p-2 rounded-xl bg-blue-50 text-blue-600">
              <Award className="w-4 h-4" />
            </div>
          </div>
          <div className="h-64 w-full">
            {attemptList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={attemptList}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" stroke="#94a3b8" fontSize={12} tickLine={false} />
                  <YAxis stroke="#94a3b8" fontSize={12} tickLine={false} allowDecimals={false} />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: "#1e293b",
                      borderRadius: "12px",
                      color: "#fff",
                      border: "none",
                    }}
                  />
                  <Line
                    type="monotone"
                    dataKey="count"
                    name="Attempts"
                    stroke="#3b82f6"
                    strokeWidth={2.5}
                    dot={{ r: 4, fill: "#3b82f6" }}
                  />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No attempt history available yet
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Charts Section 2: Pass/Fail Ratio & Popularity */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Pass vs Fail Ratio */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Outcome Distribution</h3>
          <p className="text-xs text-surface-500 mb-4">Overall passed vs failed attempts</p>
          <div className="h-56 w-full flex items-center justify-center">
            {data.totalAttempts > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <PieChart>
                  <Pie
                    data={passFailData}
                    cx="50%"
                    cy="50%"
                    innerRadius={55}
                    outerRadius={80}
                    paddingAngle={4}
                    dataKey="value"
                  >
                    {passFailData.map((entry, index) => (
                      <Cell key={`cell-${index}`} fill={PIE_COLORS[index % PIE_COLORS.length]} />
                    ))}
                  </Pie>
                  <Tooltip
                    contentStyle={{
                      backgroundColor: "#1e293b",
                      borderRadius: "12px",
                      color: "#fff",
                      border: "none",
                    }}
                  />
                  <Legend verticalAlign="bottom" height={36} />
                </PieChart>
              </ResponsiveContainer>
            ) : (
              <div className="text-sm text-surface-400">No attempts to analyze</div>
            )}
          </div>
        </div>

        {/* Popular Quizzes */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm lg:col-span-2">
          <h3 className="text-base font-semibold text-surface-900">Most Popular Quizzes</h3>
          <p className="text-xs text-surface-500 mb-4">Ranked by total student attempt count</p>
          <div className="h-56 w-full">
            {popularQuizList.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={popularQuizList}
                  layout="vertical"
                  margin={{ top: 5, right: 30, left: 40, bottom: 5 }}
                >
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis type="number" stroke="#94a3b8" fontSize={12} allowDecimals={false} />
                  <YAxis
                    dataKey="quizTitle"
                    type="category"
                    stroke="#94a3b8"
                    fontSize={11}
                    width={110}
                    tickFormatter={(val) =>
                      val && val.length > 15 ? `${val.substring(0, 15)}...` : val || ""
                    }
                  />
                  <Tooltip
                    contentStyle={{
                      backgroundColor: "#1e293b",
                      borderRadius: "12px",
                      color: "#fff",
                      border: "none",
                    }}
                  />
                  <Bar dataKey="attemptCount" name="Total Attempts" fill="#6366f1" radius={[0, 8, 8, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                No popular quiz data available yet
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default AdminDashboardPage;
