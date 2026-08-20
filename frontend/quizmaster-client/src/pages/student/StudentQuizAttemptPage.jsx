import React, { useEffect, useState, useRef, useCallback } from "react";
import { useParams, useNavigate } from "react-router-dom";
import {
  Clock,
  ChevronLeft,
  ChevronRight,
  Send,
  AlertTriangle,
  HelpCircle,
  CheckCircle2,
  Bookmark,
  RotateCcw,
} from "lucide-react";
import { studentService } from "../../services/studentService";
import { useToast } from "../../hooks/useToast";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import { formatSecondsToTime } from "../../utils/formatters";

const StudentQuizAttemptPage = () => {
  const { attemptId } = useParams();
  const navigate = useNavigate();
  const { success, error: toastError, warning } = useToast();

  const [attempt, setAttempt] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [currentIndex, setCurrentIndex] = useState(0);
  const [selectedAnswers, setSelectedAnswers] = useState({}); // { [questionId]: selectedOptionId }
  const [flaggedQuestions, setFlaggedQuestions] = useState({}); // { [questionId]: boolean }
  const [remainingSeconds, setRemainingSeconds] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [submitModal, setSubmitModal] = useState(false);

  const timerRef = useRef(null);
  const hasAutoSubmitted = useRef(false);

  // Core submission method
  const handleSubmit = useCallback(
    async (isAutoSubmit = false) => {
      if (submitting) return;
      setSubmitting(true);
      if (timerRef.current) clearInterval(timerRef.current);

      const formattedAnswers = Object.entries(selectedAnswers).map(
        ([questionId, selectedOptionId]) => ({
          questionId: Number(questionId),
          selectedOptionId: Number(selectedOptionId),
        })
      );

      try {
        await studentService.submitQuiz(attemptId, formattedAnswers);
        if (isAutoSubmit) {
          warning("Time expired! Your assessment was automatically submitted.");
        } else {
          success("Assessment submitted successfully!");
        }
        navigate(`/student/results/${attemptId}`, { replace: true });
      } catch (err) {
        toastError(err.message || "Failed to submit quiz attempt.");
        setSubmitting(false);
      }
    },
    [attemptId, selectedAnswers, submitting, navigate, success, warning, toastError]
  );

  // Fetch attempt data on mount
  useEffect(() => {
    const fetchAttempt = async () => {
      setLoading(true);
      try {
        const response = await studentService.getAttemptById(attemptId);
        if (response.status === "COMPLETED" || response.status === "TIME_EXPIRED") {
          navigate(`/student/results/${attemptId}`, { replace: true });
          return;
        }

        setAttempt(response);
        setQuestions(response.questions || []);

        // Calculate remaining seconds from server expiresAt
        if (response.expiresAt) {
          const serverExpiryMs = new Date(response.expiresAt).getTime();
          const initialRemaining = Math.max(0, Math.floor((serverExpiryMs - Date.now()) / 1000));
          setRemainingSeconds(initialRemaining);

          if (initialRemaining <= 0) {
            handleSubmit(true);
          }
        }
      } catch (err) {
        toastError(err.message || "Failed to load quiz attempt session.");
      } finally {
        setLoading(false);
      }
    };

    fetchAttempt();
  }, [attemptId, navigate, toastError, handleSubmit]);

  // Server-authoritative countdown ticker
  useEffect(() => {
    if (remainingSeconds == null || remainingSeconds <= 0 || submitting) return;

    timerRef.current = setInterval(() => {
      setRemainingSeconds((prev) => {
        if (prev <= 1) {
          clearInterval(timerRef.current);
          if (!hasAutoSubmitted.current) {
            hasAutoSubmitted.current = true;
            handleSubmit(true);
          }
          return 0;
        }
        return prev - 1;
      });
    }, 1000);

    return () => {
      if (timerRef.current) clearInterval(timerRef.current);
    };
  }, [remainingSeconds, submitting, handleSubmit]);

  // Keyboard shortcut listener
  useEffect(() => {
    const handleKeyDown = (e) => {
      if (submitting || loading || !questions.length) return;
      if (e.target.tagName === "INPUT" || e.target.tagName === "TEXTAREA") return;

      const currentQ = questions[currentIndex];
      if (!currentQ) return;

      // 1, 2, 3, 4 or A, B, C, D for options
      const optKeys = ["1", "2", "3", "4", "a", "b", "c", "d", "A", "B", "C", "D"];
      const key = e.key;

      if (optKeys.includes(key)) {
        let optIndex = -1;
        if (key >= "1" && key <= "4") optIndex = parseInt(key) - 1;
        else if (key.toLowerCase() === "a") optIndex = 0;
        else if (key.toLowerCase() === "b") optIndex = 1;
        else if (key.toLowerCase() === "c") optIndex = 2;
        else if (key.toLowerCase() === "d") optIndex = 3;

        if (optIndex >= 0 && currentQ.options && currentQ.options[optIndex]) {
          handleSelectOption(currentQ.id, currentQ.options[optIndex].id);
        }
      } else if (e.key === "ArrowLeft" && currentIndex > 0) {
        setCurrentIndex((prev) => prev - 1);
      } else if (e.key === "ArrowRight" && currentIndex < questions.length - 1) {
        setCurrentIndex((prev) => prev + 1);
      }
    };

    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [currentIndex, questions, submitting, loading]);

  const handleSelectOption = (questionId, optionId) => {
    if (submitting || remainingSeconds === 0) return;
    setSelectedAnswers((prev) => ({
      ...prev,
      [questionId]: optionId,
    }));
  };

  const handleClearOption = (questionId) => {
    if (submitting || remainingSeconds === 0) return;
    setSelectedAnswers((prev) => {
      const copy = { ...prev };
      delete copy[questionId];
      return copy;
    });
  };

  const toggleFlag = (questionId) => {
    setFlaggedQuestions((prev) => ({
      ...prev,
      [questionId]: !prev[questionId],
    }));
  };

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Preparing assessment session..." />
      </div>
    );
  }

  if (!attempt || questions.length === 0) {
    return (
      <ErrorState
        title="Assessment Unavailable"
        message="Unable to load questions for this attempt."
        onRetry={() => window.location.reload()}
      />
    );
  }

  const currentQuestion = questions[currentIndex];
  const answeredCount = Object.keys(selectedAnswers).length;
  const isLastQuestion = currentIndex === questions.length - 1;
  const isLowTime = remainingSeconds != null && remainingSeconds <= 60;
  const isCurrentAnswered = selectedAnswers[currentQuestion.id] != null;
  const isCurrentFlagged = !!flaggedQuestions[currentQuestion.id];

  return (
    <div className="max-w-6xl mx-auto space-y-6 pb-16">
      {/* Sticky Header Bar */}
      <div className="sticky top-16 z-30 bg-white/95 backdrop-blur-md rounded-2xl p-4 sm:p-5 border border-surface-200 shadow-soft flex items-center justify-between gap-4">
        <div>
          <h2 className="text-base sm:text-lg font-bold text-surface-900 leading-tight">
            {attempt.quizTitle}
          </h2>
          <p className="text-xs text-surface-500 mt-0.5">
            Question {currentIndex + 1} of {questions.length} • {answeredCount} Answered
          </p>
        </div>

        {/* Server Authoritative Timer Badge */}
        <div className="flex items-center gap-3">
          <div
            className={`flex items-center gap-2 px-4 py-2 rounded-xl font-mono text-sm sm:text-base font-bold transition-all shadow-sm ${
              isLowTime
                ? "bg-rose-600 text-white animate-pulse"
                : "bg-surface-900 text-white"
            }`}
            title="Server-authoritative timer countdown"
          >
            <Clock className="w-4 h-4" />
            <span>{formatSecondsToTime(remainingSeconds)}</span>
          </div>

          <Button
            variant="primary"
            size="md"
            onClick={() => setSubmitModal(true)}
            isLoading={submitting}
            icon={<Send className="w-4 h-4" />}
            className="hidden sm:inline-flex"
          >
            Finish & Submit
          </Button>
        </div>
      </div>

      {/* Urgent Low Time Banner */}
      {isLowTime && (
        <div className="bg-rose-50 border border-rose-200 rounded-2xl p-3.5 flex items-center gap-3 text-rose-900 text-xs font-semibold animate-fade-in">
          <AlertTriangle className="w-5 h-5 text-rose-600 flex-shrink-0" />
          <span>
            Less than 1 minute remaining! Finalize your answers. The assessment will automatically submit when the timer expires.
          </span>
        </div>
      )}

      {/* Main Attempt Body */}
      <div className="grid grid-cols-1 lg:grid-cols-4 gap-6">
        {/* Active Question Panel */}
        <div className="lg:col-span-3 space-y-6">
          <div className="bg-white rounded-3xl p-6 sm:p-8 border border-surface-200 shadow-soft space-y-6">
            {/* Question Title & Actions */}
            <div className="flex items-start justify-between gap-4">
              <div className="flex items-start gap-3">
                <span className="flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-xl bg-brand-600 text-white font-bold text-sm">
                  {currentIndex + 1}
                </span>
                <h3 className="text-lg sm:text-xl font-bold text-surface-900 leading-snug">
                  {currentQuestion.questionText}
                </h3>
              </div>
              <div className="flex items-center gap-2 flex-shrink-0">
                <button
                  type="button"
                  onClick={() => toggleFlag(currentQuestion.id)}
                  className={`p-2 rounded-xl border text-xs font-medium flex items-center gap-1.5 transition-colors ${
                    isCurrentFlagged
                      ? "bg-amber-50 border-amber-300 text-amber-700"
                      : "bg-surface-50 hover:bg-surface-100 border-surface-200 text-surface-600"
                  }`}
                  title={isCurrentFlagged ? "Remove Review Flag" : "Flag for Review"}
                >
                  <Bookmark
                    className={`w-3.5 h-3.5 ${
                      isCurrentFlagged ? "fill-amber-500 text-amber-500" : ""
                    }`}
                  />
                  <span className="hidden sm:inline">
                    {isCurrentFlagged ? "Flagged" : "Flag"}
                  </span>
                </button>
                <span className="text-xs font-semibold px-2.5 py-1.5 rounded-xl bg-surface-100 text-surface-700">
                  {currentQuestion.marks || 1} mark(s)
                </span>
              </div>
            </div>

            {/* Options List */}
            <div className="space-y-3 pt-2" role="radiogroup" aria-label="Question options">
              {(currentQuestion.options || []).map((option, optIdx) => {
                const letter = String.fromCharCode(65 + optIdx);
                const isSelected = selectedAnswers[currentQuestion.id] === option.id;

                return (
                  <button
                    key={option.id}
                    type="button"
                    role="radio"
                    aria-checked={isSelected}
                    onClick={() => handleSelectOption(currentQuestion.id, option.id)}
                    disabled={submitting}
                    className={`w-full flex items-center gap-4 p-4 rounded-2xl border text-left transition-all duration-150 cursor-pointer ${
                      isSelected
                        ? "bg-brand-50/90 border-brand-500 ring-2 ring-brand-500/20 text-brand-950 font-semibold"
                        : "bg-surface-50/50 hover:bg-surface-100/70 border-surface-200 text-surface-800"
                    }`}
                  >
                    <span
                      className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-xl font-bold text-xs transition-colors ${
                        isSelected
                          ? "bg-brand-600 text-white shadow-soft"
                          : "bg-white text-surface-600 border border-surface-200"
                      }`}
                    >
                      {letter}
                    </span>
                    <span className="flex-1 text-sm sm:text-base leading-snug">
                      {option.optionText}
                    </span>
                    {isSelected && (
                      <CheckCircle2 className="w-5 h-5 text-brand-600 flex-shrink-0" />
                    )}
                  </button>
                );
              })}
            </div>

            {/* Clear Selection helper */}
            {isCurrentAnswered && (
              <div className="flex justify-end">
                <button
                  type="button"
                  onClick={() => handleClearOption(currentQuestion.id)}
                  className="text-xs text-surface-500 hover:text-rose-600 flex items-center gap-1 transition-colors"
                >
                  <RotateCcw className="w-3 h-3" />
                  Clear my answer
                </button>
              </div>
            )}

            {/* Bottom Nav Buttons */}
            <div className="flex items-center justify-between pt-6 border-t border-surface-100">
              <Button
                variant="outline"
                size="md"
                disabled={currentIndex === 0 || submitting}
                onClick={() => setCurrentIndex((prev) => prev - 1)}
                icon={<ChevronLeft className="w-4 h-4" />}
              >
                Previous
              </Button>

              <div className="flex items-center gap-2">
                {isLastQuestion ? (
                  <Button
                    variant="primary"
                    size="md"
                    onClick={() => setSubmitModal(true)}
                    isLoading={submitting}
                    icon={<Send className="w-4 h-4" />}
                  >
                    Submit Assessment
                  </Button>
                ) : (
                  <Button
                    variant="primary"
                    size="md"
                    disabled={submitting}
                    onClick={() => setCurrentIndex((prev) => prev + 1)}
                  >
                    <span className="flex items-center gap-1.5">
                      Next
                      <ChevronRight className="w-4 h-4" />
                    </span>
                  </Button>
                )}
              </div>
            </div>
          </div>
        </div>

        {/* Question Navigator Drawer / Sidebar */}
        <div className="space-y-6">
          <div className="bg-white rounded-3xl p-6 border border-surface-200 shadow-soft space-y-4">
            <h4 className="text-sm font-bold text-surface-900 flex items-center gap-2">
              <HelpCircle className="w-4 h-4 text-brand-600" />
              Question Navigator
            </h4>

            {/* Number Grid */}
            <div className="grid grid-cols-5 gap-2">
              {questions.map((q, idx) => {
                const isCurrent = idx === currentIndex;
                const isAnswered = selectedAnswers[q.id] != null;
                const isFlagged = !!flaggedQuestions[q.id];

                return (
                  <button
                    key={q.id}
                    type="button"
                    onClick={() => setCurrentIndex(idx)}
                    className={`relative h-10 rounded-xl font-bold text-xs transition-all flex items-center justify-center ${
                      isCurrent
                        ? "bg-brand-600 text-white shadow-soft ring-2 ring-brand-600/30"
                        : isAnswered
                        ? "bg-emerald-100 text-emerald-800 border border-emerald-300 font-semibold"
                        : "bg-surface-100 text-surface-600 hover:bg-surface-200 border border-surface-200"
                    }`}
                  >
                    {idx + 1}
                    {isFlagged && (
                      <span className="absolute -top-1 -right-1 h-3 w-3 rounded-full bg-amber-500 ring-2 ring-white" />
                    )}
                  </button>
                );
              })}
            </div>

            {/* Legend */}
            <div className="pt-3 border-t border-surface-100 space-y-2 text-xs text-surface-500">
              <div className="flex items-center gap-2">
                <span className="h-3 w-3 rounded-md bg-brand-600" />
                <span>Current Question</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="h-3 w-3 rounded-md bg-emerald-100 border border-emerald-300" />
                <span>Answered ({answeredCount})</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="h-3 w-3 rounded-md bg-surface-100 border border-surface-200" />
                <span>Unanswered ({questions.length - answeredCount})</span>
              </div>
              <div className="flex items-center gap-2">
                <span className="h-3 w-3 rounded-full bg-amber-500" />
                <span>Flagged for review</span>
              </div>
            </div>

            <Button
              variant="primary"
              size="md"
              onClick={() => setSubmitModal(true)}
              isLoading={submitting}
              icon={<Send className="w-4 h-4" />}
              className="w-full sm:hidden"
            >
              Finish Assessment
            </Button>
          </div>
        </div>
      </div>

      {/* Manual Submission Confirmation Modal */}
      <ConfirmationDialog
        isOpen={submitModal}
        onClose={() => setSubmitModal(false)}
        onConfirm={() => {
          setSubmitModal(false);
          handleSubmit(false);
        }}
        isLoading={submitting}
        title="Submit Quiz Assessment?"
        message={`You have answered ${answeredCount} of ${questions.length} questions. ${
          questions.length - answeredCount > 0
            ? `Warning: You have ${questions.length - answeredCount} unanswered question(s).`
            : "All questions answered!"
        } Are you sure you want to finalize and submit your attempt?`}
        confirmText="Yes, Submit Now"
        cancelText="Review Answers"
      />
    </div>
  );
};

export default StudentQuizAttemptPage;
