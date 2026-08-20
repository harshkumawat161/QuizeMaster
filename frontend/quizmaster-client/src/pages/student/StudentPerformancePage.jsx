import React, { useEffect, useState } from "react";
import {
  Award,
  TrendingUp,
  CheckCircle2,
  BarChart3,
} from "lucide-react";
import {
  ResponsiveContainer,
  LineChart,
  Line,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from "recharts";
import { studentService } from "../../services/studentService";
import StatCard from "../../components/common/StatCard";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import { formatDate } from "../../utils/formatters";

const StudentPerformancePage = () => {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchPerformance = async () => {
    setLoading(true);
    setError(null);
    try {
      const response = await studentService.getPerformance();
      setData(response);
    } catch (err) {
      setError(err.message || "Failed to load performance analytics.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchPerformance();
  }, []);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Analyzing performance records..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchPerformance} />;
  }

  if (!data) return null;

  const performanceTimeline = (data.performanceOverTime || []).map((pt) => ({
    date: pt.date ? formatDate(pt.date) : "N/A",
    score: pt.percentage != null ? pt.percentage : pt.score != null ? pt.score : 0,
    quizTitle: pt.quizTitle,
  }));

  const categoryData = (data.categoryPerformance || []).map((cat) => ({
    categoryName: cat.categoryName,
    averagePercentage: cat.averagePercentage != null ? cat.averagePercentage : 0,
    quizzesAttempted: cat.quizzesAttempted || 0,
  }));

  return (
    <div className="space-y-8 pb-12">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Student Performance Analytics
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          In-depth evaluation of your scores, topic mastery, and assessment history.
        </p>
      </div>

      {/* KPI Stats */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
        <StatCard
          title="Average Score"
          value={`${data.averagePercentage ? data.averagePercentage.toFixed(1) : data.averageScore ? data.averageScore.toFixed(1) : 0}%`}
          subtitle="Across all completed quizzes"
          icon={<TrendingUp className="w-6 h-6" />}
          color="brand"
        />
        <StatCard
          title="Highest Score"
          value={`${data.highestScore ? data.highestScore.toFixed(1) : 0}%`}
          subtitle={`Lowest: ${data.lowestScore ? data.lowestScore.toFixed(1) : 0}%`}
          icon={<Award className="w-6 h-6" />}
          color="emerald"
        />
        <StatCard
          title="Total Attempts"
          value={data.totalAttempts || 0}
          subtitle="Completed assessments"
          icon={<BarChart3 className="w-6 h-6" />}
          color="purple"
        />
        <StatCard
          title="Passed / Failed"
          value={`${data.passedAttempts || 0} / ${data.failedAttempts || 0}`}
          subtitle={`${data.totalAttempts ? Math.round(((data.passedAttempts || 0) / data.totalAttempts) * 100) : 0}% success rate`}
          icon={<CheckCircle2 className="w-6 h-6" />}
          color="blue"
        />
      </div>

      {/* Charts Section */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Performance Over Time */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Score Timeline</h3>
          <p className="text-xs text-surface-500 mb-4">Historical score progression over time</p>
          <div className="h-64 w-full">
            {performanceTimeline.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={performanceTimeline}>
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
                No attempt history to plot
              </div>
            )}
          </div>
        </div>

        {/* Category Performance */}
        <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm">
          <h3 className="text-base font-semibold text-surface-900">Category Mastery</h3>
          <p className="text-xs text-surface-500 mb-4">Subject-wise average score breakdown</p>
          <div className="h-64 w-full">
            {categoryData.length > 0 ? (
              <ResponsiveContainer width="100%" height="100%">
                <BarChart data={categoryData} layout="vertical">
                  <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                  <XAxis type="number" stroke="#94a3b8" fontSize={11} domain={[0, 100]} />
                  <YAxis
                    dataKey="categoryName"
                    type="category"
                    stroke="#94a3b8"
                    fontSize={11}
                    width={100}
                  />
                  <Tooltip
                    contentStyle={{ backgroundColor: "#1e293b", borderRadius: "12px", color: "#fff", border: "none" }}
                    formatter={(val) => [`${val}%`, "Mastery"]}
                  />
                  <Bar dataKey="averagePercentage" name="Avg Score" fill="#8b5cf6" radius={[0, 8, 8, 0]} />
                </BarChart>
              </ResponsiveContainer>
            ) : (
              <div className="h-full flex items-center justify-center text-sm text-surface-400">
                Complete assessments in different categories to see mastery metrics
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default StudentPerformancePage;
