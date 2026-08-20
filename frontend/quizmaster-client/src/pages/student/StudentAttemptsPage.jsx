import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { History, Eye, Award, Clock, ArrowRight, Compass } from "lucide-react";
import { studentService } from "../../services/studentService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Button from "../../components/common/Button";
import EmptyState from "../../components/common/EmptyState";
import { formatDate, formatDateTime, formatSecondsToTime, getStatusColor } from "../../utils/formatters";

const StudentAttemptsPage = () => {
  const { error: toastError } = useToast();
  const [attempts, setAttempts] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchAttempts = async () => {
      setLoading(true);
      try {
        const response = await studentService.getMyAttempts();
        setAttempts(response || []);
      } catch (err) {
        toastError(err.message || "Failed to load attempt history.");
      } finally {
        setLoading(false);
      }
    };

    fetchAttempts();
  }, [toastError]);

  const headers = [
    { label: "Assessment Title", className: "w-1/3" },
    { label: "Attempt #" },
    { label: "Score" },
    { label: "Outcome" },
    { label: "Time Taken" },
    { label: "Completed On" },
    { label: "Action", align: "right" },
  ];

  return (
    <div className="space-y-6 pb-12">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            My Quiz Attempts
          </h1>
          <p className="mt-1 text-sm text-surface-500">
            Review your past exam submissions, scores, and access question review sheets.
          </p>
        </div>
        <Link to="/student/quizzes">
          <Button variant="primary" size="md" icon={<Compass className="w-4 h-4" />}>
            Explore Quizzes
          </Button>
        </Link>
      </div>

      {/* Attempts Table */}
      <Table
        headers={headers}
        isLoading={loading}
        isEmpty={!loading && attempts.length === 0}
        emptyTitle="No quiz attempts found"
        emptyDescription="You haven't attempted any quizzes yet. Explore our published assessments to get started."
      >
        {attempts.map((att) => (
          <tr key={att.id} className="hover:bg-surface-50/70 transition-colors">
            <td className="px-6 py-4">
              <div className="flex items-center gap-3">
                <div className="h-9 w-9 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center font-bold">
                  <Award className="w-5 h-5" />
                </div>
                <div className="font-semibold text-surface-900">
                  {att.quizTitle || `Quiz #${att.quizId}`}
                </div>
              </div>
            </td>
            <td className="px-6 py-4 text-sm font-medium text-surface-600 whitespace-nowrap">
              Attempt #{att.attemptNumber}
            </td>
            <td className="px-6 py-4 whitespace-nowrap">
              <span className="font-bold text-surface-900 text-sm">
                {att.percentage != null ? `${att.percentage.toFixed(1)}%` : "—"}
              </span>
              <span className="text-xs text-surface-400 ml-1.5">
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
            <td className="px-6 py-4 text-sm text-surface-500 whitespace-nowrap">
              {formatSecondsToTime(att.timeTakenSeconds)}
            </td>
            <td className="px-6 py-4 text-sm text-surface-500 whitespace-nowrap">
              {formatDateTime(att.startedAt)}
            </td>
            <td className="px-6 py-4 text-right whitespace-nowrap">
              <Link to={`/student/results/${att.id}`}>
                <Button variant="ghost" size="sm" icon={<Eye className="w-4 h-4" />}>
                  View Result
                </Button>
              </Link>
            </td>
          </tr>
        ))}
      </Table>
    </div>
  );
};

export default StudentAttemptsPage;
