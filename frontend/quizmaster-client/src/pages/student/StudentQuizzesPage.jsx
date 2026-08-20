import React, { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import {
  Search,
  Compass,
  Clock,
  HelpCircle,
  Award,
  ArrowRight,
} from "lucide-react";
import { studentService } from "../../services/studentService";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Input from "../../components/common/Input";
import Select from "../../components/common/Select";
import Button from "../../components/common/Button";
import Pagination from "../../components/common/Pagination";
import LoadingSpinner from "../../components/common/LoadingSpinner";
import EmptyState from "../../components/common/EmptyState";
import { getDifficultyColor, formatDurationMinutes } from "../../utils/formatters";

const StudentQuizzesPage = () => {
  const { error: toastError } = useToast();
  const [quizzes, setQuizzes] = useState([]);
  const [categories, setCategories] = useState([]);
  const [pageData, setPageData] = useState({ page: 0, size: 9, totalPages: 1, totalElements: 0 });

  const [search, setSearch] = useState("");
  const [categoryId, setCategoryId] = useState("");
  const [difficulty, setDifficulty] = useState("");
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminService.getAllCategoriesList().then((res) => setCategories(res || []));
  }, []);

  const fetchQuizzes = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const params = {
        page,
        size: pageData.size,
        search: search || undefined,
        categoryId: categoryId || undefined,
        difficulty: difficulty || undefined,
      };
      const response = await studentService.getPublishedQuizzes(params);
      setQuizzes(response.content || []);
      setPageData({
        page: response.page,
        size: response.size,
        totalPages: response.totalPages,
        totalElements: response.totalElements,
      });
    } catch (err) {
      toastError(err.message || "Failed to load published quizzes.");
    } finally {
      setLoading(false);
    }
  }, [pageData.size, search, categoryId, difficulty, toastError]);

  useEffect(() => {
    fetchQuizzes(0);
  }, [fetchQuizzes]);

  return (
    <div className="space-y-8 pb-12">
      {/* Header */}
      <div>
        <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-surface-900 font-sans">
          Explore Quizzes
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          Discover available assessments across various topics and test your skills.
        </p>
      </div>

      {/* Search & Filter Controls */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex flex-col md:flex-row items-center gap-3">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            fetchQuizzes(0);
          }}
          className="flex-1 w-full flex items-center gap-2"
        >
          <Input
            placeholder="Search by quiz title or subject..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            icon={<Search className="w-4 h-4" />}
            className="w-full"
          />
          <Button type="submit" variant="secondary" size="md">
            Search
          </Button>
        </form>

        <div className="flex items-center gap-2.5 w-full md:w-auto">
          <Select
            placeholder="All Categories"
            value={categoryId}
            onChange={(e) => setCategoryId(e.target.value)}
            className="w-full md:w-44"
            options={[
              { value: "", label: "All Categories" },
              ...categories.map((c) => ({ value: c.id, label: c.name })),
            ]}
          />
          <Select
            placeholder="All Difficulties"
            value={difficulty}
            onChange={(e) => setDifficulty(e.target.value)}
            className="w-full md:w-36"
            options={[
              { value: "", label: "All Difficulties" },
              { value: "EASY", label: "Easy" },
              { value: "MEDIUM", label: "Medium" },
              { value: "HARD", label: "Hard" },
            ]}
          />
        </div>
      </div>

      {/* Quizzes Grid */}
      {loading ? (
        <div className="py-20 flex justify-center">
          <LoadingSpinner size="lg" text="Searching published quizzes..." />
        </div>
      ) : quizzes.length === 0 ? (
        <EmptyState
          icon={<Compass className="w-8 h-8 text-brand-500" />}
          title="No quizzes match your filters"
          description="Try broadening your search term or clearing category and difficulty filters."
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          {quizzes.map((quiz) => {
            const hasAttemptsLeft = quiz.remainingAttempts > 0;
            const durationMins = quiz.duration || quiz.durationMinutes || 0;
            const totalQ = quiz.totalQuestions || quiz.questionCount || 0;

            return (
              <div
                key={quiz.id}
                className="bg-white rounded-3xl border border-surface-200/90 shadow-soft hover:shadow-md transition-all flex flex-col justify-between overflow-hidden group"
              >
                <div className="p-6 space-y-4">
                  {/* Top Badges */}
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-xs font-semibold px-2.5 py-1 rounded-lg bg-surface-100 text-surface-700">
                      {quiz.categoryName || "General"}
                    </span>
                    <span
                      className={`text-[11px] font-bold px-2.5 py-0.5 rounded-lg border ${getDifficultyColor(
                        quiz.difficulty
                      )}`}
                    >
                      {quiz.difficulty}
                    </span>
                  </div>

                  {/* Title & Description */}
                  <div>
                    <h3 className="text-lg font-bold text-surface-900 leading-snug group-hover:text-brand-600 transition-colors">
                      {quiz.title}
                    </h3>
                    <p className="mt-2 text-xs text-surface-500 line-clamp-2 leading-relaxed">
                      {quiz.description || "Comprehensive test of skills and core domain concepts."}
                    </p>
                  </div>

                  {/* Meta Specs */}
                  <div className="pt-2 grid grid-cols-3 gap-2 border-t border-surface-100 text-center">
                    <div className="p-2 rounded-xl bg-surface-50">
                      <div className="flex items-center justify-center gap-1 text-surface-400 mb-0.5">
                        <HelpCircle className="w-3.5 h-3.5" />
                      </div>
                      <div className="text-xs font-bold text-surface-800">
                        {totalQ}
                      </div>
                      <div className="text-[10px] text-surface-500">Questions</div>
                    </div>

                    <div className="p-2 rounded-xl bg-surface-50">
                      <div className="flex items-center justify-center gap-1 text-surface-400 mb-0.5">
                        <Clock className="w-3.5 h-3.5" />
                      </div>
                      <div className="text-xs font-bold text-surface-800">
                        {formatDurationMinutes(durationMins)}
                      </div>
                      <div className="text-[10px] text-surface-500">Duration</div>
                    </div>

                    <div className="p-2 rounded-xl bg-surface-50">
                      <div className="flex items-center justify-center gap-1 text-surface-400 mb-0.5">
                        <Award className="w-3.5 h-3.5" />
                      </div>
                      <div className="text-xs font-bold text-surface-800">
                        {quiz.passingPercentage}%
                      </div>
                      <div className="text-[10px] text-surface-500">Pass Mark</div>
                    </div>
                  </div>
                </div>

                {/* Footer Action */}
                <div className="p-6 pt-0">
                  <div className="flex items-center justify-between mb-3 text-xs">
                    <span className="text-surface-500 font-medium">Attempts remaining:</span>
                    <span
                      className={`font-bold ${
                        hasAttemptsLeft ? "text-brand-600" : "text-rose-600"
                      }`}
                    >
                      {quiz.remainingAttempts} of {quiz.maxAttempts}
                    </span>
                  </div>

                  <Link to={`/student/quizzes/${quiz.id}`} className="w-full">
                    <Button
                      variant={hasAttemptsLeft ? "primary" : "secondary"}
                      size="md"
                      className="w-full justify-between"
                      disabled={!hasAttemptsLeft}
                    >
                      <span>{hasAttemptsLeft ? "View Assessment" : "Attempts Exhausted"}</span>
                      <ArrowRight className="w-4 h-4" />
                    </Button>
                  </Link>
                </div>
              </div>
            );
          })}
        </div>
      )}

      {/* Pagination */}
      <Pagination
        currentPage={pageData.page}
        totalPages={pageData.totalPages}
        totalElements={pageData.totalElements}
        pageSize={pageData.size}
        onPageChange={(p) => fetchQuizzes(p)}
      />
    </div>
  );
};

export default StudentQuizzesPage;
