import React, { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import {
  Plus,
  Search,
  BookOpen,
  Edit2,
  Trash2,
  HelpCircle,
  UploadCloud,
  EyeOff,
  Clock,
} from "lucide-react";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Pagination from "../../components/common/Pagination";
import Input from "../../components/common/Input";
import Select from "../../components/common/Select";
import Button from "../../components/common/Button";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import { getDifficultyColor, getStatusColor, formatDurationMinutes } from "../../utils/formatters";

const AdminQuizzesPage = () => {
  const { success, error: toastError } = useToast();
  const [quizzes, setQuizzes] = useState([]);
  const [categories, setCategories] = useState([]);
  const [pageData, setPageData] = useState({
    page: 0,
    size: 10,
    totalPages: 1,
    totalElements: 0,
  });

  const [search, setSearch] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [difficulty, setDifficulty] = useState("");
  const [status, setStatus] = useState("");
  const [loading, setLoading] = useState(true);

  // Dialogs
  const [publishDialog, setPublishDialog] = useState({ isOpen: false, quiz: null, action: null });
  const [deleteDialog, setDeleteDialog] = useState({ isOpen: false, quiz: null });
  const [actionLoading, setActionLoading] = useState(false);

  const fetchCategories = async () => {
    try {
      const list = await adminService.getAllCategoriesList();
      setCategories(list || []);
    } catch (err) {
      console.error("Failed to load category filters:", err);
    }
  };

  const fetchQuizzes = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const params = {
        page,
        size: pageData.size,
        search: search || undefined,
        categoryId: categoryId || undefined,
        difficulty: difficulty || undefined,
        status: status || undefined,
      };
      const response = await adminService.getQuizzes(params);
      setQuizzes(response.content || []);
      setPageData({
        page: response.page,
        size: response.size,
        totalPages: response.totalPages,
        totalElements: response.totalElements,
      });
    } catch (err) {
      toastError(err.message || "Failed to load quizzes.");
    } finally {
      setLoading(false);
    }
  }, [pageData.size, search, categoryId, difficulty, status, toastError]);

  useEffect(() => {
    fetchCategories();
  }, []);

  useEffect(() => {
    fetchQuizzes(0);
  }, [fetchQuizzes]);

  const handlePublishToggle = async () => {
    if (!publishDialog.quiz) return;
    setActionLoading(true);
    try {
      if (publishDialog.action === "publish") {
        await adminService.publishQuiz(publishDialog.quiz.id);
        success("Quiz published successfully! It is now visible to students.");
      } else {
        await adminService.unpublishQuiz(publishDialog.quiz.id);
        success("Quiz unpublished successfully.");
      }
      setPublishDialog({ isOpen: false, quiz: null, action: null });
      fetchQuizzes(pageData.page);
    } catch (err) {
      toastError(err.message || "Failed to update quiz publishing state.");
    } finally {
      setActionLoading(false);
    }
  };

  const handleDeleteQuiz = async () => {
    if (!deleteDialog.quiz) return;
    setActionLoading(true);
    try {
      await adminService.deleteQuiz(deleteDialog.quiz.id);
      success("Quiz deleted successfully.");
      setDeleteDialog({ isOpen: false, quiz: null });
      fetchQuizzes(pageData.page);
    } catch (err) {
      toastError(err.message || "Failed to delete quiz.");
    } finally {
      setActionLoading(false);
    }
  };

  const headers = [
    { label: "Quiz Details", className: "w-1/3" },
    { label: "Category" },
    { label: "Difficulty" },
    { label: "Questions", align: "center" },
    { label: "Status" },
    { label: "Pass Mark" },
    { label: "Actions", align: "right" },
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            Quiz Management
          </h1>
          <p className="mt-1 text-sm text-surface-500">
            Create, configure, publish, and manage online exams and assessments.
          </p>
        </div>
        <Link to="/admin/quizzes/create">
          <Button variant="primary" size="md" icon={<Plus className="w-4 h-4" />}>
            Create Quiz
          </Button>
        </Link>
      </div>

      {/* Filter Bar */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex flex-col lg:flex-row items-center gap-3">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            fetchQuizzes(0);
          }}
          className="flex-1 w-full flex items-center gap-2"
        >
          <Input
            placeholder="Search quizzes by title..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            icon={<Search className="w-4 h-4" />}
            className="w-full"
          />
          <Button type="submit" variant="secondary" size="md">
            Search
          </Button>
        </form>

        <div className="flex flex-wrap items-center gap-2.5 w-full lg:w-auto">
          <Select
            placeholder="All Categories"
            value={categoryId}
            onChange={(e) => setCategoryId(e.target.value)}
            className="w-36"
            options={[
              { value: "", label: "All Categories" },
              ...categories.map((c) => ({ value: c.id, label: c.name })),
            ]}
          />
          <Select
            placeholder="All Difficulties"
            value={difficulty}
            onChange={(e) => setDifficulty(e.target.value)}
            className="w-36"
            options={[
              { value: "", label: "All Difficulties" },
              { value: "EASY", label: "Easy" },
              { value: "MEDIUM", label: "Medium" },
              { value: "HARD", label: "Hard" },
            ]}
          />
          <Select
            placeholder="All Statuses"
            value={status}
            onChange={(e) => setStatus(e.target.value)}
            className="w-36"
            options={[
              { value: "", label: "All Statuses" },
              { value: "DRAFT", label: "Draft" },
              { value: "PUBLISHED", label: "Published" },
              { value: "UNPUBLISHED", label: "Unpublished" },
            ]}
          />
        </div>
      </div>

      {/* Quizzes Table */}
      <Table
        headers={headers}
        isLoading={loading}
        isEmpty={!loading && quizzes.length === 0}
        emptyTitle="No quizzes found"
        emptyDescription="Create your first quiz or adjust your search filters."
      >
        {quizzes.map((quiz) => (
          <tr key={quiz.id} className="hover:bg-surface-50/70 transition-colors">
            <td className="px-6 py-4">
              <div className="flex items-start gap-3">
                <div className="h-9 w-9 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center font-bold flex-shrink-0 mt-0.5">
                  <BookOpen className="w-5 h-5" />
                </div>
                <div>
                  <div className="font-semibold text-surface-900 leading-tight">
                    {quiz.title}
                  </div>
                  <div className="text-xs text-surface-500 mt-1 flex items-center gap-2">
                    <span className="flex items-center gap-1">
                      <Clock className="w-3 h-3 text-surface-400" />
                      {formatDurationMinutes(quiz.duration || quiz.durationMinutes)}
                    </span>
                    <span>•</span>
                    <span>Max {quiz.maxAttempts} attempts</span>
                  </div>
                </div>
              </div>
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-surface-600">
              {quiz.categoryName || "Unassigned"}
            </td>
            <td className="px-6 py-4 whitespace-nowrap">
              <span
                className={`inline-flex items-center px-2.5 py-1 rounded-lg text-xs font-semibold border ${getDifficultyColor(
                  quiz.difficulty
                )}`}
              >
                {quiz.difficulty}
              </span>
            </td>
            <td className="px-6 py-4 text-center whitespace-nowrap">
              <Link to={`/admin/quizzes/${quiz.id}/questions`}>
                <span className="inline-flex items-center gap-1 px-3 py-1 rounded-xl text-xs font-semibold bg-brand-50 text-brand-700 hover:bg-brand-100 transition-colors">
                  <HelpCircle className="w-3.5 h-3.5" />
                  {quiz.totalQuestions || quiz.questionCount || 0} Questions
                </span>
              </Link>
            </td>
            <td className="px-6 py-4 whitespace-nowrap">
              <span
                className={`inline-flex items-center px-2.5 py-1 rounded-lg text-xs font-semibold border ${getStatusColor(
                  quiz.status
                )}`}
              >
                {quiz.status}
              </span>
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm font-semibold text-surface-800">
              {quiz.passingPercentage}%
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
              <div className="flex items-center justify-end gap-1.5">
                <Link to={`/admin/quizzes/${quiz.id}/questions`}>
                  <Button variant="ghost" size="sm" icon={<HelpCircle className="w-4 h-4 text-brand-600" />}>
                    Questions
                  </Button>
                </Link>
                <Link to={`/admin/quizzes/${quiz.id}/edit`}>
                  <Button variant="ghost" size="sm" icon={<Edit2 className="w-4 h-4 text-surface-600" />}>
                    Edit
                  </Button>
                </Link>
                {quiz.status !== "PUBLISHED" ? (
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-emerald-600 hover:text-emerald-700 hover:bg-emerald-50"
                    icon={<UploadCloud className="w-4 h-4" />}
                    onClick={() =>
                      setPublishDialog({ isOpen: true, quiz, action: "publish" })
                    }
                  >
                    Publish
                  </Button>
                ) : (
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-amber-600 hover:text-amber-700 hover:bg-amber-50"
                    icon={<EyeOff className="w-4 h-4" />}
                    onClick={() =>
                      setPublishDialog({ isOpen: true, quiz, action: "unpublish" })
                    }
                  >
                    Unpublish
                  </Button>
                )}
                <Button
                  variant="ghost"
                  size="sm"
                  className="text-rose-600 hover:text-rose-700 hover:bg-rose-50"
                  icon={<Trash2 className="w-4 h-4" />}
                  onClick={() => setDeleteDialog({ isOpen: true, quiz })}
                >
                  Delete
                </Button>
              </div>
            </td>
          </tr>
        ))}
      </Table>

      {/* Pagination */}
      <Pagination
        currentPage={pageData.page}
        totalPages={pageData.totalPages}
        totalElements={pageData.totalElements}
        pageSize={pageData.size}
        onPageChange={(newPage) => fetchQuizzes(newPage)}
      />

      {/* Publish / Unpublish Dialog */}
      <ConfirmationDialog
        isOpen={publishDialog.isOpen}
        onClose={() => setPublishDialog({ isOpen: false, quiz: null, action: null })}
        onConfirm={handlePublishToggle}
        isLoading={actionLoading}
        title={`${publishDialog.action === "publish" ? "Publish" : "Unpublish"} Quiz`}
        message={
          publishDialog.action === "publish"
            ? `Publish "${publishDialog.quiz?.title}"? Ensure at least 1 question is configured before publishing.`
            : `Unpublish "${publishDialog.quiz?.title}"? Students will no longer be able to discover or start this quiz.`
        }
        confirmText={publishDialog.action === "publish" ? "Publish Quiz" : "Unpublish Quiz"}
        isDanger={publishDialog.action === "unpublish"}
      />

      {/* Delete Quiz Dialog */}
      <ConfirmationDialog
        isOpen={deleteDialog.isOpen}
        onClose={() => setDeleteDialog({ isOpen: false, quiz: null })}
        onConfirm={handleDeleteQuiz}
        isLoading={actionLoading}
        title="Delete Quiz"
        message={`Are you sure you want to delete "${deleteDialog.quiz?.title}"? All associated questions and past attempt records will be removed.`}
        confirmText="Delete Quiz"
        isDanger={true}
      />
    </div>
  );
};

export default AdminQuizzesPage;
