import React, { useEffect, useState } from "react";
import { useParams, useNavigate, Link } from "react-router-dom";
import {
  ArrowLeft,
  Clock,
  HelpCircle,
  Award,
  AlertTriangle,
  Play,
  ShieldCheck,
} from "lucide-react";
import { studentService } from "../../services/studentService";
import { useToast } from "../../hooks/useToast";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import { getDifficultyColor, formatDurationMinutes } from "../../utils/formatters";

const StudentQuizDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { error: toastError } = useToast();

  const [quiz, setQuiz] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [startModal, setStartModal] = useState(false);
  const [starting, setStarting] = useState(false);

  useEffect(() => {
    const fetchQuiz = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await studentService.getPublishedQuizById(id);
        setQuiz(response);
      } catch (err) {
        setError(err.message || "Failed to load quiz details.");
      } finally {
        setLoading(false);
      }
    };

    fetchQuiz();
  }, [id]);

  const handleStartAttempt = async () => {
    setStarting(true);
    try {
      const startRes = await studentService.startQuiz(quiz.id);
      setStartModal(false);
      navigate(`/student/quiz/${startRes.attemptId}`);
    } catch (err) {
      toastError(err.message || "Unable to start quiz attempt.");
      setStarting(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading assessment details..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={() => window.location.reload()} />;
  }

  if (!quiz) return null;

  const hasAttemptsLeft = quiz.remainingAttempts > 0;
  const durationMins = quiz.duration || quiz.durationMinutes || 0;
  const totalQ = quiz.totalQuestions || quiz.questionCount || 0;

  return (
    <div className="max-w-4xl mx-auto space-y-8 pb-12">
      {/* Back Button */}
      <Link to="/student/quizzes">
        <Button variant="outline" size="sm" icon={<ArrowLeft className="w-4 h-4" />}>
          Back to Quizzes
        </Button>
      </Link>

      {/* Hero Card */}
      <div className="bg-white rounded-3xl p-6 sm:p-10 border border-surface-200 shadow-soft space-y-6">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <span className="text-xs font-semibold px-3 py-1 rounded-xl bg-surface-100 text-surface-700">
            {quiz.categoryName || "General Track"}
          </span>
          <span
            className={`text-xs font-bold px-3 py-1 rounded-xl border ${getDifficultyColor(
              quiz.difficulty
            )}`}
          >
            {quiz.difficulty} Difficulty
          </span>
        </div>

        <div>
          <h1 className="text-2xl sm:text-4xl font-extrabold tracking-tight text-surface-900 font-sans">
            {quiz.title}
          </h1>
          <p className="mt-3 text-sm sm:text-base text-surface-600 leading-relaxed">
            {quiz.description || "Comprehensive test of skills and core domain concepts."}
          </p>
        </div>

        {/* Specifications Grid */}
        <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 pt-4 border-t border-surface-100">
          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <Clock className="w-4 h-4 text-brand-600" />
              <span className="text-xs font-semibold text-surface-500">Duration</span>
            </div>
            <p className="text-lg font-bold text-surface-900">
              {formatDurationMinutes(durationMins)}
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <HelpCircle className="w-4 h-4 text-brand-600" />
              <span className="text-xs font-semibold text-surface-500">Total Questions</span>
            </div>
            <p className="text-lg font-bold text-surface-900">
              {totalQ}
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <Award className="w-4 h-4 text-emerald-600" />
              <span className="text-xs font-semibold text-surface-500">Passing Score</span>
            </div>
            <p className="text-lg font-bold text-surface-900">
              {quiz.passingPercentage}%
            </p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <ShieldCheck className="w-4 h-4 text-purple-600" />
              <span className="text-xs font-semibold text-surface-500">Attempts Remaining</span>
            </div>
            <p className="text-lg font-bold text-surface-900">
              {quiz.remainingAttempts} <span className="text-xs font-normal text-surface-500">of {quiz.maxAttempts}</span>
            </p>
          </div>
        </div>

        {/* Instructions & Guidelines */}
        <div className="rounded-2xl bg-brand-50/60 border border-brand-100 p-5 text-sm text-brand-950 space-y-2">
          <h4 className="font-bold flex items-center gap-2">
            <ShieldCheck className="w-4 h-4 text-brand-600" />
            Assessment Guidelines & Invariants:
          </h4>
          <ul className="space-y-1.5 text-xs text-brand-900 list-disc list-inside">
            <li>The assessment timer is <strong>server-authoritative</strong>. The countdown begins immediately upon starting.</li>
            <li>If the timer reaches zero, your answers will be automatically finalized and submitted.</li>
            <li>You can navigate freely between questions using the Question Navigator before submission.</li>
            <li>Each question has exactly one correct answer. No negative marking is applied.</li>
          </ul>
        </div>

        {/* Action Button */}
        <div className="pt-2 flex flex-col sm:flex-row items-center justify-between gap-4">
          <div className="text-xs text-surface-500">
            {!hasAttemptsLeft && (
              <span className="text-rose-600 font-semibold flex items-center gap-1">
                <AlertTriangle className="w-4 h-4" />
                You have used all {quiz.maxAttempts} allowed attempts for this quiz.
              </span>
            )}
          </div>
          <Button
            variant="primary"
            size="lg"
            disabled={!hasAttemptsLeft}
            onClick={() => setStartModal(true)}
            icon={<Play className="w-5 h-5 fill-current" />}
            className="w-full sm:w-auto px-8"
          >
            Start Assessment Now
          </Button>
        </div>
      </div>

      {/* Start Confirmation Dialog */}
      <ConfirmationDialog
        isOpen={startModal}
        onClose={() => setStartModal(false)}
        onConfirm={handleStartAttempt}
        isLoading={starting}
        title="Ready to Begin?"
        message={`You are about to start "${quiz.title}". You will have ${formatDurationMinutes(
          durationMins
        )} to complete all ${totalQ} questions. The timer will start immediately.`}
        confirmText="Yes, Start Exam"
        cancelText="Cancel"
      />
    </div>
  );
};

export default StudentQuizDetailPage;
