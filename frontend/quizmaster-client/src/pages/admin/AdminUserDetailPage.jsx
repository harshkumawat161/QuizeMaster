import React, { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import { ArrowLeft, User, Mail, Calendar, Award, CheckCircle2, XCircle, Clock } from "lucide-react";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import StatCard from "../../components/common/StatCard";
import Table from "../../components/common/Table";
import Button from "../../components/common/Button";
import { formatDate, formatDateTime, formatSecondsToTime, getStatusColor } from "../../utils/formatters";

const AdminUserDetailPage = () => {
  const { id } = useParams();
  const { error: toastError } = useToast();

  const [user, setUser] = useState(null);
  const [attempts, setAttempts] = useState([]);
  const [performance, setPerformance] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  const fetchUserData = async () => {
    setLoading(true);
    setError(null);
    try {
      const [userRes, attemptsRes, perfRes] = await Promise.all([
        adminService.getUserById(id),
        adminService.getUserAttempts(id),
        adminService.getUserPerformance(id),
      ]);
      setUser(userRes);
      setAttempts(attemptsRes || []);
      setPerformance(perfRes);
    } catch (err) {
      setError(err.message || "Failed to load user profile details.");
      toastError(err.message || "Error loading user.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchUserData();
  }, [id]);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading user profile and attempt history..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchUserData} />;
  }

  if (!user) return null;

  const attemptHeaders = [
    { label: "Quiz Title" },
    { label: "Attempt #" },
    { label: "Score" },
    { label: "Status" },
    { label: "Time Taken" },
    { label: "Date" },
  ];

  return (
    <div className="space-y-8">
      {/* Back Button & Title */}
      <div className="flex items-center gap-4">
        <Link to="/admin/users">
          <Button variant="outline" size="sm" icon={<ArrowLeft className="w-4 h-4" />}>
            Back to Users
          </Button>
        </Link>
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            User Profile: {user.name}
          </h1>
          <p className="text-xs text-surface-500">Student ID: #{user.id}</p>
        </div>
      </div>

      {/* User Information Card */}
      <div className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm flex flex-col md:flex-row items-start md:items-center justify-between gap-6">
        <div className="flex items-center gap-4">
          <div className="h-16 w-16 rounded-2xl bg-brand-600 text-white font-bold text-2xl flex items-center justify-center shadow-soft">
            {user.name?.charAt(0)?.toUpperCase()}
          </div>
          <div>
            <h2 className="text-lg font-bold text-surface-900">{user.name}</h2>
            <div className="flex flex-wrap items-center gap-3 mt-1 text-sm text-surface-500">
              <span className="flex items-center gap-1">
                <Mail className="w-4 h-4 text-surface-400" />
                {user.email}
              </span>
              <span>•</span>
              <span className="flex items-center gap-1">
                <Calendar className="w-4 h-4 text-surface-400" />
                Joined {formatDate(user.createdAt)}
              </span>
            </div>
          </div>
        </div>
        <div className="flex items-center gap-2.5">
          <span className="px-3 py-1 rounded-xl text-xs font-semibold bg-surface-100 text-surface-700 border border-surface-200">
            {user.role}
          </span>
          <span
            className={`px-3 py-1 rounded-xl text-xs font-semibold border ${getStatusColor(
              user.status
            )}`}
          >
            {user.status}
          </span>
        </div>
      </div>

      {/* Aggregate Stats */}
      {performance && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-5">
          <StatCard
            title="Quizzes Attempted"
            value={performance.totalQuizzesAttempted || 0}
            icon={<Award className="w-6 h-6" />}
            color="brand"
          />
          <StatCard
            title="Quizzes Passed"
            value={performance.totalPassed || 0}
            icon={<CheckCircle2 className="w-6 h-6" />}
            color="emerald"
          />
          <StatCard
            title="Quizzes Failed"
            value={performance.totalFailed || 0}
            icon={<XCircle className="w-6 h-6" />}
            color="rose"
          />
          <StatCard
            title="Average Score"
            value={`${performance.averageScore ? performance.averageScore.toFixed(1) : 0}%`}
            subtitle={`Highest: ${performance.highestScore ? performance.highestScore.toFixed(1) : 0}%`}
            icon={<Award className="w-6 h-6" />}
            color="purple"
          />
        </div>
      )}

      {/* Attempt History */}
      <div className="space-y-4">
        <h3 className="text-lg font-bold text-surface-900">Quiz Attempt History</h3>
        <Table
          headers={attemptHeaders}
          isLoading={false}
          isEmpty={attempts.length === 0}
          emptyTitle="No quiz attempts recorded"
          emptyDescription="This student has not attempted any quizzes yet."
        >
          {attempts.map((att) => (
            <tr key={att.id} className="hover:bg-surface-50/70 transition-colors">
              <td className="px-6 py-4 font-semibold text-surface-900">
                {att.quizTitle || `Quiz #${att.quizId}`}
              </td>
              <td className="px-6 py-4 text-sm text-surface-600 font-medium">
                #{att.attemptNumber}
              </td>
              <td className="px-6 py-4">
                <span className="font-bold text-surface-900">
                  {att.percentage != null ? `${att.percentage.toFixed(1)}%` : "N/A"}
                </span>
                <span className="text-xs text-surface-500 ml-1.5">
                  ({att.score || 0} pts)
                </span>
              </td>
              <td className="px-6 py-4 whitespace-nowrap">
                <span
                  className={`inline-flex items-center px-2.5 py-1 rounded-lg text-xs font-semibold border ${getStatusColor(
                    att.status
                  )}`}
                >
                  {att.status}
                </span>
              </td>
              <td className="px-6 py-4 text-sm text-surface-500">
                {formatSecondsToTime(att.timeTakenSeconds)}
              </td>
              <td className="px-6 py-4 text-sm text-surface-500 whitespace-nowrap">
                {formatDateTime(att.startedAt)}
              </td>
            </tr>
          ))}
        </Table>
      </div>
    </div>
  );
};

export default AdminUserDetailPage;
