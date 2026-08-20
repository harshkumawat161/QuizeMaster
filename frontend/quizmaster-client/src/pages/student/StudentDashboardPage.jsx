import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import {
  Compass,
  Award,
  CheckCircle2,
  TrendingUp,
  Sparkles,
} from "lucide-react";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from "recharts";
import { useAuth } from "../../hooks/useAuth";
import { studentService } from "../../services/studentService";
import StatCard from "../../components/common/StatCard";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import { formatDate, formatDateTime, getStatusColor } from "../../utils/formatters";

const StudentDashboardPage = () => {
  const { user } = useAuth();
  const [dashboard, setDashboard] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchDashboard = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await studentService.getDashboard();
      setDashboard(response);
    } catch (err) {
      setError(err.message || "Failed to load student dashboard.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchDashboard();
  }, []);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading your dashboard..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchDashboard} />;
  }

  const scoreTimelineData = (dashboard?.scoreOverTime || dashboard?.scoreTimeline || []).map(
    (pt) => ({
      date: pt.date ? formatDate(pt.date) : "N/A",
      score: pt.percentage != null ? pt.percentage : pt.score != null ? pt.score : 0,
      quizTitle: pt.quizTitle,
    })
  );

  return (
    <div className="space-y-8 pb-12">
      {/* Welcome Banner */}
      <div className="relative overflow-hidden rounded-3xl bg-gradient-to-r from-brand-700 via-brand-600 to-indigo-800 p-6 sm:p-8 text-white shadow-soft">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div>
            <span className="inline-flex items-center gap-1.5 px-3 py-1 rounded-full bg-white/15 text-xs font-semibold backdrop-blur-md mb-3">
              <Sparkles className="w-3.5 h-3.5" />
              Assessment Center
            </span>
            <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight text-white font-sans">
              Welcome back, {user?.name || "Student"}!
            </h1>
            <p className="mt-1 text-sm text-brand-100 max-w-lg">
              Test your knowledge, track your progress over time, and climb the leaderboard rankings.
            </p>
          </div>
          <Link to="/student/quizzes">
            <Button
              variant="secondary"
              size="lg"
              className="bg-white text-brand-800 hover:bg-brand-50 border-none font-bold shadow-md hover:shadow-lg"
              icon={<Compass className="w-5 h-5 text-brand-600" />}
            >
              Explore Quizzes
            </Button>
          </Link>
        </div>
      </div>

      {/* KPI Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <StatCard
          title="Quizzes Attempted"
          value={dashboard?.totalQuizzesAttempted || 0}
          subtitle={`${dashboard?.totalQuestionsAnswered || 0} questions answered`}
          icon={<Award className="w-6 h-6" />}
          color="brand"
        />
        <StatCard
          title="Passed Assessments"
          value={dashboard?.totalPassed || 0}
          subtitle={`${dashboard?.totalFailed || 0} failed attempts`}
          icon={<CheckCircle2 className="w-6 h-6" />}
          color="emerald"
        />
        <StatCard
          title="Average Score"
          value={`${dashboard?.averageScore ? dashboard.averageScore.toFixed(1) : 0}%`}
          subtitle="Across all attempts"
          icon={<TrendingUp className="w-6 h-6" />}
          color="purple"
        />
        <StatCard
          title="Highest Score"
          value={`${dashboard?.highestScore ? dashboard.highestScore.toFixed(1) : 0}%`}
          subtitle="Personal best"
          icon={<Award className="w-6 h-6" />}
          color="blue"
        />
      </div>

      {/* Score Progress Chart & Recent Attempts Grid */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        {/* Score Timeline Chart */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm lg:col-span-2">
          <div className="flex items-center justify-between mb-4">
            <div>
              <h3 className="text-base font-semibold text-surface-900">Score Timeline</h3>
              <p className="text-xs text-surface-500">Your score percentages over completed quizzes</p>
            </div>
            <div className="p-2 rounded-xl bg-brand-50 text-brand-600">
              <TrendingUp className="w-4 h-4" />
            </div>
          </div>
          <div className="h-64 w-full">
            {scoreTimelineData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={scoreTimelineData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis dataKey="date" stroke="#94a3b8" fontSize={11} />
                  <YAxis stroke="#94a3b8" fontSize={11} domain={[0, 100]} />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                    formatter={(val) => [`${val}%`, "Score"]}
                  />
                  <Line
                    type="monotone"
                    dataKey="score"
                    name="Score %"
                    stroke="#6366f1"
                    strokeWidth={3}
                    dot={{ r: 4, fill: "#6366f1" }}
                  />
                </LineChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                Complete your first quiz to visualize score progression
              </div>
            )}
          </div>
        </div>

        {/* Recent Attempts */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm flex flex-col">
          <div className="flex items-center justify-between mb-4">
            <h3 className="text-base font-semibold text-surface-900">Recent Attempts</h3>
            <Link to="/student/attempts" className="text-xs font-semibold text-brand-600 hover:text-brand-700">
              View All
            </Link>
          </div>

          <div className="flex-1 divide-y divide-surface-100 overflow-y-auto max-h-64">
            {!dashboard?.recentAttempts || dashboard.recentAttempts.length === 0 ? (
              <div className="py-8 text-center text-sm text-surface-400">
                No recent attempts yet
              </div>
            ) : (
              dashboard.recentAttempts.map((att) => (
                <Link
                  key={att.id || att.attemptId}
                  to={`/student/results/${att.id || att.attemptId}`}
                  className="py-3 flex items-center justify-between group hover:bg-surface-50 -mx-2 px-2 rounded-xl transition-colors"
                >
                  <div className="min-w-0 pr-2">
                    <h4 className="text-xs font-bold text-surface-900 truncate group-hover:text-brand-600 transition-colors">
                      {att.quizTitle}
                    </h4>
                    <p className="text-[11px] text-surface-400 mt-0.5">
                      {formatDate(att.startedAt || att.completedAt)}
                    </p>
                  </div>
                  <div className="flex items-center gap-2 flex-shrink-0">
                    <span className="text-xs font-bold text-surface-900">
                      {att.percentage != null
                        ? `${att.percentage.toFixed(1)}%`
                        : att.score != null
                        ? `${att.score}%`
                        : "—"}
                    </span>
                    <span
                      className={`text-[10px] font-semibold px-2 py-0.5 rounded border ${getStatusColor(
                        att.status
                      )}`}
                    >
                      {att.status}
                    </span>
                  </div>
                </Link>
              ))
            )}
          </div>

          <div className="mt-4 pt-4 border-t border-surface-100">
            <Link to="/student/quizzes" className="w-full">
              <Button variant="primary" size="sm" className="w-full">
                Browse New Quizzes
              </Button>
            </Link>
          </div>
        </div>
      </div>
    </div>
  );
};

export default StudentDashboardPage;
