import React, { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import {
  Award,
  CheckCircle2,
  XCircle,
  Clock,
  FileText,
  Compass,
  AlertTriangle,
} from "lucide-react";
import { studentService } from "../../services/studentService";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import { formatSecondsToTime, formatDateTime, getStatusColor } from "../../utils/formatters";

const StudentResultPage = () => {
  const { attemptId } = useParams();
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchResult = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await studentService.getResult(attemptId);
        setResult(response);
      } catch (err) {
        setError(err.message || "Failed to load quiz results.");
      } finally {
        setLoading(false);
      }
    };

    fetchResult();
  }, [attemptId]);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Calculating and finalizing assessment results..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={() => window.location.reload()} />;
  }

  if (!result) return null;

  const isPassed =
    result.passed !== undefined
      ? result.passed
      : result.status === "COMPLETED" &&
        result.percentage >= (result.passingPercentage || 60);

  const displayScore = result.score !== undefined ? result.score : result.obtainedMarks || 0;

  return (
    <div className="max-w-4xl mx-auto space-y-8 pb-16">
      {/* Result Card */}
      <div className="bg-white rounded-3xl p-6 sm:p-10 border border-surface-200 shadow-soft text-center space-y-6">
        {/* Outcome Header Banner */}
        <div className="flex flex-col items-center">
          <div
            className={`h-20 w-20 rounded-3xl flex items-center justify-center shadow-soft mb-4 ${
              isPassed
                ? "bg-emerald-100 text-emerald-600"
                : result.status === "TIME_EXPIRED"
                ? "bg-amber-100 text-amber-600"
                : "bg-rose-100 text-rose-600"
            }`}
          >
            {isPassed ? (
              <Award className="w-10 h-10" />
            ) : result.status === "TIME_EXPIRED" ? (
              <Clock className="w-10 h-10" />
            ) : (
              <XCircle className="w-10 h-10" />
            )}
          </div>

          <span
            className={`px-4 py-1 rounded-full text-xs font-extrabold uppercase tracking-wider border ${getStatusColor(
              isPassed ? "PASSED" : result.status
            )}`}
          >
            {isPassed ? "PASSED" : result.status === "TIME_EXPIRED" ? "TIME EXPIRED" : "FAILED"}
          </span>

          <h1 className="text-2xl sm:text-3xl font-extrabold text-surface-900 mt-3 font-sans">
            {result.quizTitle}
          </h1>
          <p className="text-xs text-surface-500 mt-1">
            Attempt #{result.attemptNumber} • Completed on {formatDateTime(result.completedAt)}
          </p>
        </div>

        {/* Score Hero Display */}
        <div className="py-6 px-4 rounded-3xl bg-surface-50 border border-surface-100 flex flex-col sm:flex-row items-center justify-around gap-6">
          <div>
            <span className="text-xs font-semibold uppercase tracking-wider text-surface-500">
              Overall Percentage
            </span>
            <p className="text-4xl sm:text-5xl font-black text-brand-600 mt-1">
              {result.percentage != null ? `${result.percentage.toFixed(1)}%` : "0%"}
            </p>
            <p className="text-xs text-surface-500 mt-1">
              Pass mark: {result.passingPercentage}%
            </p>
          </div>

          <div className="h-12 w-px bg-surface-200 hidden sm:block" />

          <div>
            <span className="text-xs font-semibold uppercase tracking-wider text-surface-500">
              Score Obtained
            </span>
            <p className="text-3xl sm:text-4xl font-bold text-surface-900 mt-1">
              {displayScore}{" "}
              <span className="text-lg font-normal text-surface-400">
                / {result.totalMarks || 0} pts
              </span>
            </p>
            <p className="text-xs text-surface-500 mt-1">
              Time taken: {formatSecondsToTime(result.timeTakenSeconds)}
            </p>
          </div>
        </div>

        {/* Question Breakdown Stats */}
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 text-left">
          <div className="p-4 rounded-2xl bg-emerald-50/70 border border-emerald-200">
            <div className="flex items-center gap-2 text-emerald-700 mb-1">
              <CheckCircle2 className="w-4 h-4" />
              <span className="text-xs font-bold uppercase">Correct Answers</span>
            </div>
            <p className="text-2xl font-extrabold text-emerald-950">
              {result.correctAnswers || 0}
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-rose-50/70 border border-rose-200">
            <div className="flex items-center gap-2 text-rose-700 mb-1">
              <XCircle className="w-4 h-4" />
              <span className="text-xs font-bold uppercase">Incorrect Answers</span>
            </div>
            <p className="text-2xl font-extrabold text-rose-950">
              {result.incorrectAnswers || 0}
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-100 border border-surface-200">
            <div className="flex items-center gap-2 text-surface-600 mb-1">
              <AlertTriangle className="w-4 h-4" />
              <span className="text-xs font-bold uppercase">Unanswered</span>
            </div>
            <p className="text-2xl font-extrabold text-surface-900">
              {result.unanswered || 0}
            </p>
          </div>
        </div>

        {/* Action Buttons */}
        <div className="pt-6 border-t border-surface-100 flex flex-col sm:flex-row items-center justify-center gap-3">
          <Link to={`/student/results/${attemptId}/review`} className="w-full sm:w-auto">
            <Button
              variant="primary"
              size="lg"
              icon={<FileText className="w-5 h-5" />}
              className="w-full sm:w-auto"
            >
              Review Detailed Answers
            </Button>
          </Link>
          <Link to="/student/quizzes" className="w-full sm:w-auto">
            <Button
              variant="outline"
              size="lg"
              icon={<Compass className="w-5 h-5" />}
              className="w-full sm:w-auto"
            >
              Explore More Quizzes
            </Button>
          </Link>
        </div>
      </div>
    </div>
  );
};

export default StudentResultPage;
