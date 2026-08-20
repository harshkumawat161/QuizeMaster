import React, { useEffect, useState, useCallback } from "react";
import { useParams, Link } from "react-router-dom";
import { useForm } from "react-hook-form";
import {
  ArrowLeft,
  Plus,
  Edit2,
  Trash2,
  CheckCircle2,
  UploadCloud,
  FileQuestion,
} from "lucide-react";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Button from "../../components/common/Button";
import Input from "../../components/common/Input";
import Select from "../../components/common/Select";
import Modal from "../../components/common/Modal";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import ErrorState from "../../components/common/ErrorState";
import { getDifficultyColor, getStatusColor } from "../../utils/formatters";

const AdminQuestionsPage = () => {
  const { id: quizId } = useParams();
  const { success, error: toastError } = useToast();

  const [quiz, setQuiz] = useState(null);
  const [questions, setQuestions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  // Modal states
  const [formModal, setFormModal] = useState({ isOpen: false, question: null });
  const [deleteDialog, setDeleteDialog] = useState({ isOpen: false, question: null });
  const [submitting, setSubmitting] = useState(false);

  // Form state
  const [options, setOptions] = useState([
    { text: "", isCorrect: true },
    { text: "", isCorrect: false },
    { text: "", isCorrect: false },
    { text: "", isCorrect: false },
  ]);

  const {
    register,
    handleSubmit,
    setValue,
    reset,
    formState: { errors },
  } = useForm({
    defaultValues: {
      questionText: "",
      marks: 1,
      difficulty: "MEDIUM",
      explanation: "",
    },
  });

  const fetchData = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const [quizData, questionsData] = await Promise.all([
        adminService.getQuizById(quizId),
        adminService.getQuestionsByQuizId(quizId),
      ]);
      setQuiz(quizData);
      setQuestions(questionsData || []);
    } catch (err) {
      setError(err.message || "Failed to load quiz questions.");
    } finally {
      setLoading(false);
    }
  }, [quizId]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  const handleOpenAdd = () => {
    reset({
      questionText: "",
      marks: 1,
      difficulty: "MEDIUM",
      explanation: "",
    });
    setOptions([
      { text: "", isCorrect: true },
      { text: "", isCorrect: false },
      { text: "", isCorrect: false },
      { text: "", isCorrect: false },
    ]);
    setFormModal({ isOpen: true, question: null });
  };

  const handleOpenEdit = (q) => {
    setValue("questionText", q.questionText);
    setValue("marks", q.marks || 1);
    setValue("difficulty", q.difficulty || "MEDIUM");
    setValue("explanation", q.explanation || "");

    const mappedOptions = (q.options || []).map((opt) => ({
      id: opt.id,
      text: opt.optionText,
      isCorrect: opt.isCorrect,
    }));

    // Ensure 4 options
    while (mappedOptions.length < 4) {
      mappedOptions.push({ text: "", isCorrect: false });
    }

    setOptions(mappedOptions);
    setFormModal({ isOpen: true, question: q });
  };

  const handleOptionTextChange = (index, text) => {
    setOptions((prev) => {
      const next = [...prev];
      next[index] = { ...next[index], text };
      return next;
    });
  };

  const handleCorrectOptionSelect = (index) => {
    setOptions((prev) =>
      prev.map((opt, i) => ({
        ...opt,
        isCorrect: i === index,
      }))
    );
  };

  const handleFormSubmit = async (data) => {
    // Validate options: All 4 non-empty, exactly 1 correct
    for (let i = 0; i < options.length; i++) {
      if (!options[i].text || !options[i].text.trim()) {
        toastError(`Please provide text for Option ${String.fromCharCode(65 + i)}.`);
        return;
      }
    }

    const correctCount = options.filter((o) => o.isCorrect).length;
    if (correctCount !== 1) {
      toastError("Please designate exactly one correct option.");
      return;
    }

    setSubmitting(true);
    const payload = {
      questionText: data.questionText,
      marks: Number(data.marks),
      difficulty: data.difficulty,
      explanation: data.explanation || "",
      options: options.map((opt) => ({
        ...(opt.id ? { id: opt.id } : {}),
        optionText: opt.text.trim(),
        isCorrect: opt.isCorrect,
      })),
    };

    try {
      if (formModal.question) {
        await adminService.updateQuestion(formModal.question.id, payload);
        success("Question updated successfully!");
      } else {
        await adminService.addQuestionToQuiz(quizId, payload);
        success("Question added to quiz successfully!");
      }
      setFormModal({ isOpen: false, question: null });
      fetchData();
    } catch (err) {
      toastError(err.message || "Failed to save question.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleDeleteQuestion = async () => {
    if (!deleteDialog.question) return;
    setSubmitting(true);
    try {
      await adminService.deleteQuestion(deleteDialog.question.id);
      success("Question deleted successfully!");
      setDeleteDialog({ isOpen: false, question: null });
      fetchData();
    } catch (err) {
      toastError(err.message || "Failed to delete question.");
    } finally {
      setSubmitting(false);
    }
  };

  const handlePublishQuiz = async () => {
    try {
      await adminService.publishQuiz(quizId);
      success("Quiz published successfully! Students can now attempt this quiz.");
      fetchData();
    } catch (err) {
      toastError(err.message || "Cannot publish quiz without questions.");
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading quiz questions..." />
      </div>
    );
  }

  if (error) {
    return <ErrorState message={error} onRetry={fetchData} />;
  }

  return (
    <div className="space-y-8">
      {/* Back Navigation & Header */}
      <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
        <div className="flex items-center gap-4">
          <Link to="/admin/quizzes">
            <Button variant="outline" size="sm" icon={<ArrowLeft className="w-4 h-4" />}>
              Back to Quizzes
            </Button>
          </Link>
          <div>
            <div className="flex items-center gap-2.5">
              <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
                {quiz?.title}
              </h1>
              <span
                className={`px-2.5 py-0.5 rounded-lg text-xs font-semibold border ${getStatusColor(
                  quiz?.status
                )}`}
              >
                {quiz?.status}
              </span>
            </div>
            <p className="text-xs text-surface-500 mt-1">
              Category: {quiz?.categoryName || "General"} • {questions.length} total questions
            </p>
          </div>
        </div>

        <div className="flex items-center gap-3">
          {quiz?.status !== "PUBLISHED" && (
            <Button
              variant="success"
              size="md"
              icon={<UploadCloud className="w-4 h-4" />}
              disabled={questions.length === 0}
              onClick={handlePublishQuiz}
            >
              Publish Quiz
            </Button>
          )}
          <Button
            variant="primary"
            size="md"
            icon={<Plus className="w-4 h-4" />}
            onClick={handleOpenAdd}
          >
            Add Question
          </Button>
        </div>
      </div>

      {/* Question Cards List */}
      {questions.length === 0 ? (
        <div className="bg-white p-12 rounded-3xl border-2 border-dashed border-surface-200 text-center">
          <div className="h-14 w-14 rounded-2xl bg-brand-50 text-brand-600 flex items-center justify-center mx-auto mb-4">
            <FileQuestion className="w-7 h-7" />
          </div>
          <h3 className="text-base font-semibold text-surface-900">No questions added yet</h3>
          <p className="mt-1 text-sm text-surface-500 max-w-sm mx-auto">
            A quiz requires at least 1 question before it can be published to students.
          </p>
          <div className="mt-6">
            <Button
              variant="primary"
              size="md"
              icon={<Plus className="w-4 h-4" />}
              onClick={handleOpenAdd}
            >
              Add First Question
            </Button>
          </div>
        </div>
      ) : (
        <div className="space-y-4">
          {questions.map((q, qIndex) => (
            <div
              key={q.id}
              className="bg-white p-6 rounded-2xl border border-surface-200 shadow-sm transition-all hover:border-surface-300"
            >
              {/* Question Header */}
              <div className="flex items-start justify-between gap-4">
                <div className="flex items-start gap-3">
                  <span className="flex h-7 w-7 flex-shrink-0 items-center justify-center rounded-lg bg-brand-600 font-bold text-white text-xs">
                    {qIndex + 1}
                  </span>
                  <div>
                    <h3 className="text-base font-semibold text-surface-900 leading-snug">
                      {q.questionText}
                    </h3>
                    <div className="flex items-center gap-2 mt-1.5 text-xs text-surface-500">
                      <span className="font-semibold text-surface-700">{q.marks || 1} mark(s)</span>
                      <span>•</span>
                      <span
                        className={`px-2 py-0.5 rounded text-[11px] font-semibold border ${getDifficultyColor(
                          q.difficulty
                        )}`}
                      >
                        {q.difficulty}
                      </span>
                    </div>
                  </div>
                </div>

                <div className="flex items-center gap-1.5 flex-shrink-0">
                  <Button
                    variant="ghost"
                    size="sm"
                    icon={<Edit2 className="w-4 h-4 text-surface-600" />}
                    onClick={() => handleOpenEdit(q)}
                  >
                    Edit
                  </Button>
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-rose-600 hover:text-rose-700 hover:bg-rose-50"
                    icon={<Trash2 className="w-4 h-4" />}
                    onClick={() => setDeleteDialog({ isOpen: true, question: q })}
                  >
                    Delete
                  </Button>
                </div>
              </div>

              {/* Options Grid */}
              <div className="mt-5 grid grid-cols-1 sm:grid-cols-2 gap-3">
                {(q.options || []).map((opt, optIdx) => {
                  const letter = String.fromCharCode(65 + optIdx);
                  return (
                    <div
                      key={opt.id || optIdx}
                      className={`flex items-center gap-3 p-3.5 rounded-xl border text-sm transition-all ${
                        opt.isCorrect
                          ? "bg-emerald-50/80 border-emerald-300 text-emerald-950 font-medium"
                          : "bg-surface-50 border-surface-200 text-surface-700"
                      }`}
                    >
                      <span
                        className={`flex h-6 w-6 flex-shrink-0 items-center justify-center rounded-md font-bold text-xs ${
                          opt.isCorrect
                            ? "bg-emerald-600 text-white"
                            : "bg-surface-200 text-surface-700"
                        }`}
                      >
                        {letter}
                      </span>
                      <span className="flex-1">{opt.optionText}</span>
                      {opt.isCorrect && (
                        <CheckCircle2 className="w-4 h-4 text-emerald-600 flex-shrink-0" />
                      )}
                    </div>
                  );
                })}
              </div>

              {/* Explanation Note */}
              {q.explanation && (
                <div className="mt-4 p-3.5 rounded-xl bg-surface-50 border border-surface-200/80 text-xs text-surface-600">
                  <span className="font-semibold text-surface-800">Explanation: </span>
                  {q.explanation}
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      {/* Add / Edit Question Modal */}
      <Modal
        isOpen={formModal.isOpen}
        onClose={() => setFormModal({ isOpen: false, question: null })}
        title={formModal.question ? "Edit Question" : "Add MCQ Question"}
        subtitle="Provide the question prompt, 4 options, and mark exactly 1 correct answer."
        size="lg"
      >
        <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-5">
          <div className="space-y-1.5">
            <label className="block text-sm font-medium text-surface-700">
              Question Text <span className="text-rose-500">*</span>
            </label>
            <textarea
              rows={3}
              placeholder="e.g. Which of the following annotations declares a class as a Spring configuration?"
              className="block w-full rounded-xl border border-surface-200 bg-white p-3 text-surface-900 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
              {...register("questionText", {
                required: "Question text is required",
                minLength: { value: 5, message: "Question text must be at least 5 characters" },
              })}
            />
            {errors.questionText && (
              <p className="text-xs font-medium text-rose-600">{errors.questionText.message}</p>
            )}
          </div>

          <div className="grid grid-cols-2 gap-4">
            <Input
              label="Marks"
              type="number"
              placeholder="1"
              error={errors.marks?.message}
              required
              {...register("marks", {
                required: "Marks is required",
                min: { value: 1, message: "Minimum 1 mark" },
                max: { value: 50, message: "Maximum 50 marks" },
              })}
            />
            <Select
              label="Difficulty"
              {...register("difficulty")}
              options={[
                { value: "EASY", label: "Easy" },
                { value: "MEDIUM", label: "Medium" },
                { value: "HARD", label: "Hard" },
              ]}
            />
          </div>

          {/* 4 Options Editor */}
          <div className="space-y-3 pt-2">
            <label className="block text-sm font-semibold text-surface-800">
              Multiple Choice Options <span className="text-xs font-normal text-surface-500">(Select the radio button next to the correct answer)</span>
            </label>

            {options.map((opt, idx) => {
              const letter = String.fromCharCode(65 + idx);
              return (
                <div key={idx} className="flex items-center gap-3">
                  <button
                    type="button"
                    onClick={() => handleCorrectOptionSelect(idx)}
                    className={`flex h-9 w-9 flex-shrink-0 items-center justify-center rounded-xl font-bold text-xs transition-all cursor-pointer ${
                      opt.isCorrect
                        ? "bg-emerald-600 text-white shadow-soft ring-2 ring-emerald-600/30"
                        : "bg-surface-100 text-surface-600 hover:bg-surface-200"
                    }`}
                    title={opt.isCorrect ? "Correct Option" : "Click to set as Correct Option"}
                  >
                    {letter}
                  </button>
                  <input
                    type="text"
                    value={opt.text}
                    onChange={(e) => handleOptionTextChange(idx, e.target.value)}
                    placeholder={`Option ${letter} text...`}
                    className={`block w-full rounded-xl border py-2.5 px-3.5 text-sm transition-all focus:outline-none focus:ring-2 ${
                      opt.isCorrect
                        ? "border-emerald-300 bg-emerald-50/40 text-emerald-950 focus:border-emerald-500 focus:ring-emerald-500/20"
                        : "border-surface-200 bg-white text-surface-900 focus:border-brand-500 focus:ring-brand-500/20"
                    }`}
                  />
                </div>
              );
            })}
          </div>

          {/* Explanation */}
          <div className="space-y-1.5 pt-2 border-t border-surface-100">
            <label className="block text-sm font-medium text-surface-700">
              Explanation (Optional)
            </label>
            <textarea
              rows={2}
              placeholder="Explanation shown to students after completed quiz review..."
              className="block w-full rounded-xl border border-surface-200 bg-white p-3 text-surface-900 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
              {...register("explanation")}
            />
          </div>

          <div className="flex items-center justify-end gap-3 pt-4 border-t border-surface-100">
            <Button
              variant="outline"
              size="md"
              onClick={() => setFormModal({ isOpen: false, question: null })}
              disabled={submitting}
            >
              Cancel
            </Button>
            <Button type="submit" variant="primary" size="md" isLoading={submitting}>
              {formModal.question ? "Update Question" : "Add Question"}
            </Button>
          </div>
        </form>
      </Modal>

      {/* Delete Question Dialog */}
      <ConfirmationDialog
        isOpen={deleteDialog.isOpen}
        onClose={() => setDeleteDialog({ isOpen: false, question: null })}
        onConfirm={handleDeleteQuestion}
        isLoading={submitting}
        title="Delete Question"
        message="Are you sure you want to delete this question? This action cannot be undone."
        confirmText="Delete Question"
        isDanger={true}
      />
    </div>
  );
};

export default AdminQuestionsPage;
