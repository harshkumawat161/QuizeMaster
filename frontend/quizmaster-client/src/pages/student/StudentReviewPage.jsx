import React, { useEffect, useState } from "react";
import { useParams, Link } from "react-router-dom";
import {
  ArrowLeft,
  CheckCircle2,
  XCircle,
  AlertCircle,
  HelpCircle,
  Award,
  BookOpen,
} from "lucide-react";
import { studentService } from "../../services/studentService";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";

const StudentReviewPage = () => {
  const { attemptId } = useParams();
  const [review, setReview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    const fetchReview = async () => {
      setLoading(true);
      setError(null);
      try {
        const response = await studentService.getReview(attemptId);
        setReview(response);
      } catch (err) {
        setError(err.message || "Failed to load answer review.");
      } finally {
        setLoading(false);
      }
    };

    fetchReview();
  }, [attemptId]);

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading question-by-question review..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={() => window.location.reload()} />;
  }

  if (!review) return null;

  return (
    <div className="max-w-4xl mx-auto space-y-8 pb-16">
      {/* Header */}
      <div className="flex items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <Link to={`/student/results/${attemptId}`}>
            <Button variant="outline" size="sm" icon={<ArrowLeft className="w-4 h-4" />}>
              Back to Result
            </Button>
          </Link>
          <div>
            <h1 className="text-xl sm:text-2xl font-bold tracking-tight text-surface-900 font-sans">
              Assessment Review: {review.quizTitle}
            </h1>
            <p className="text-xs text-surface-500">
              Review your answers, correct keys, and question explanations.
            </p>
          </div>
        </div>
      </div>

      {/* Questions Review List */}
      <div className="space-y-6">
        {(review.questions || []).map((q, qIdx) => {
          const isCorrect = q.isCorrect;
          const isUnanswered = !q.selectedOptionId;

          return (
            <div
              key={q.questionId || qIdx}
              className={`bg-white rounded-3xl p-6 sm:p-8 border shadow-soft space-y-5 ${
                isCorrect
                  ? "border-emerald-200"
                  : isUnanswered
                  ? "border-surface-200"
                  : "border-rose-200"
              }`}
            >
              {/* Question Header & Status */}
              <div className="flex items-start justify-between gap-4">
                <div className="flex items-start gap-3">
                  <span
                    className={`flex h-8 w-8 flex-shrink-0 items-center justify-center rounded-xl font-bold text-xs text-white ${
                      isCorrect
                        ? "bg-emerald-600"
                        : isUnanswered
                        ? "bg-surface-400"
                        : "bg-rose-600"
                    }`}
                  >
                    {qIdx + 1}
                  </span>
                  <h3 className="text-base sm:text-lg font-bold text-surface-900 leading-snug">
                    {q.questionText}
                  </h3>
                </div>

                <div className="flex items-center gap-2 flex-shrink-0">
                  <span
                    className={`inline-flex items-center gap-1 px-3 py-1 rounded-xl text-xs font-bold ${
                      isCorrect
                        ? "bg-emerald-100 text-emerald-800"
                        : isUnanswered
                        ? "bg-surface-100 text-surface-600"
                        : "bg-rose-100 text-rose-800"
                    }`}
                  >
                    {isCorrect ? (
                      <>
                        <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />
                        Correct (+{q.marksObtained || 0} pts)
                      </>
                    ) : isUnanswered ? (
                      <>
                        <AlertCircle className="w-3.5 h-3.5 text-surface-500" />
                        Unanswered (0 pts)
                      </>
                    ) : (
                      <>
                        <XCircle className="w-3.5 h-3.5 text-rose-600" />
                        Incorrect (0 pts)
                      </>
                    )}
                  </span>
                </div>
              </div>

              {/* Options Breakdown */}
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3 pt-2">
                {(q.options || []).map((opt, optIdx) => {
                  const letter = String.fromCharCode(65 + optIdx);
                  const isSelected = q.selectedOptionId === opt.id;
                  const isCorrectOption = q.correctOptionId === opt.id || opt.isCorrect;

                  let styleClass = "bg-surface-50 border-surface-200 text-surface-700";

                  if (isCorrectOption) {
                    styleClass =
                      "bg-emerald-50 border-emerald-300 ring-2 ring-emerald-500/20 text-emerald-950 font-semibold";
                  } else if (isSelected && !isCorrectOption) {
                    styleClass =
                      "bg-rose-50 border-rose-300 ring-2 ring-rose-500/20 text-rose-950 font-semibold";
                  }

                  return (
                    <div
                      key={opt.id || optIdx}
                      className={`flex items-center gap-3.5 p-3.5 rounded-2xl border text-sm transition-all ${styleClass}`}
                    >
                      <span
                        className={`flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-lg font-bold text-xs ${
                          isCorrectOption
                            ? "bg-emerald-600 text-white"
                            : isSelected
                            ? "bg-rose-600 text-white"
                            : "bg-surface-200 text-surface-700"
                        }`}
                      >
                        {letter}
                      </span>
                      <span className="flex-1 text-sm leading-snug">{opt.optionText}</span>
                      {isCorrectOption && (
                        <span className="text-[11px] font-bold text-emerald-700 bg-emerald-100/80 px-2 py-0.5 rounded-md">
                          Correct Key
                        </span>
                      )}
                      {isSelected && !isCorrectOption && (
                        <span className="text-[11px] font-bold text-rose-700 bg-rose-100/80 px-2 py-0.5 rounded-md">
                          Your Answer
                        </span>
                      )}
                    </div>
                  );
                })}
              </div>

              {/* Explanation Text */}
              {q.explanation && (
                <div className="p-4 rounded-2xl bg-brand-50/60 border border-brand-100 text-xs text-brand-950 leading-relaxed">
                  <span className="font-bold text-brand-900 block mb-1">Explanation:</span>
                  {q.explanation}
                </div>
              )}
            </div>
          );
        })}
      </div>
    </div>
  );
};

export default StudentReviewPage;
