import React, { useEffect, useState, useCallback } from "react";
import { Plus, Search, Edit2, Trash2, FolderTree, BookOpen } from "lucide-react";
import { useForm } from "react-hook-form";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Pagination from "../../components/common/Pagination";
import Input from "../../components/common/Input";
import Button from "../../components/common/Button";
import Modal from "../../components/common/Modal";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import { formatDate, formatDurationMinutes } from "../../utils/formatters";

const AdminCategoriesPage = () => {
  const { success, error: toastError } = useToast();
  const [categories, setCategories] = useState([]);
  const [pageData, setPageData] = useState({
    page: 0,
    size: 10,
    totalPages: 1,
    totalElements: 0,
  });
  const [search, setSearch] = useState("");
  const [loading, setLoading] = useState(true);

  // Form Modal States
  const [formModal, setFormModal] = useState({ isOpen: false, category: null });
  const [deleteDialog, setDeleteDialog] = useState({ isOpen: false, category: null });
  const [quizzesModal, setQuizzesModal] = useState({ isOpen: false, category: null, quizzes: [], loading: false });
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    formState: { errors },
  } = useForm();

  const fetchCategories = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const response = await adminService.getCategories({
        page,
        size: pageData.size,
        search: search || undefined,
      });
      setCategories(response.content || []);
      setPageData({
        page: response.page,
        size: response.size,
        totalPages: response.totalPages,
        totalElements: response.totalElements,
      });
    } catch (err) {
      toastError(err.message || "Failed to load categories.");
    } finally {
      setLoading(false);
    }
  }, [pageData.size, search, toastError]);

  useEffect(() => {
    fetchCategories(0);
  }, [fetchCategories]);

  const handleOpenAdd = () => {
    reset({ name: "", description: "" });
    setFormModal({ isOpen: true, category: null });
  };

  const handleOpenEdit = (cat) => {
    setValue("name", cat.name);
    setValue("description", cat.description || "");
    setFormModal({ isOpen: true, category: cat });
  };

  const handleFormSubmit = async (data) => {
    setSubmitting(true);
    try {
      if (formModal.category) {
        await adminService.updateCategory(formModal.category.id, data);
        success("Category updated successfully!");
      } else {
        await adminService.createCategory(data);
        success("Category created successfully!");
      }
      setFormModal({ isOpen: false, category: null });
      fetchCategories(pageData.page);
    } catch (err) {
      toastError(err.message || "Failed to save category.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleDeleteCategory = async () => {
    if (!deleteDialog.category) return;
    setSubmitting(true);
    try {
      await adminService.deleteCategory(deleteDialog.category.id);
      success("Category deleted successfully!");
      setDeleteDialog({ isOpen: false, category: null });
      fetchCategories(pageData.page);
    } catch (err) {
      toastError(err.message || "Cannot delete category containing quizzes.");
    } finally {
      setSubmitting(false);
    }
  };

  const handleViewQuizzes = async (cat) => {
    setQuizzesModal({ isOpen: true, category: cat, quizzes: [], loading: true });
    try {
      const list = await adminService.getCategoryQuizzes(cat.id);
      setQuizzesModal({ isOpen: true, category: cat, quizzes: list || [], loading: false });
    } catch (err) {
      toastError(err.message || "Failed to load quizzes in this category.");
      setQuizzesModal({ isOpen: false, category: null, quizzes: [], loading: false });
    }
  };

  const headers = [
    { label: "Category Name", className: "w-1/3" },
    { label: "Description", className: "w-1/3" },
    { label: "Quizzes", align: "center" },
    { label: "Created Date" },
    { label: "Actions", align: "right" },
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            Category Management
          </h1>
          <p className="mt-1 text-sm text-surface-500">
            Organize quizzes into structured learning tracks and subjects.
          </p>
        </div>
        <Button
          variant="primary"
          size="md"
          icon={<Plus className="w-4 h-4" />}
          onClick={handleOpenAdd}
        >
          Add Category
        </Button>
      </div>

      {/* Search Bar */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex items-center gap-3">
        <form
          onSubmit={(e) => {
            e.preventDefault();
            fetchCategories(0);
          }}
          className="flex-1 flex items-center gap-2"
        >
          <Input
            placeholder="Search categories by name..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            icon={<Search className="w-4 h-4" />}
            className="w-full"
          />
          <Button type="submit" variant="secondary" size="md">
            Search
          </Button>
        </form>
      </div>

      {/* Categories Table */}
      <Table
        headers={headers}
        isLoading={loading}
        isEmpty={!loading && categories.length === 0}
        emptyTitle="No categories found"
        emptyDescription="Create your first category to start organizing quizzes."
      >
        {categories.map((cat) => (
          <tr key={cat.id} className="hover:bg-surface-50/70 transition-colors">
            <td className="px-6 py-4">
              <div className="flex items-center gap-3">
                <div className="h-9 w-9 rounded-xl bg-brand-50 text-brand-600 flex items-center justify-center font-bold">
                  <FolderTree className="w-5 h-5" />
                </div>
                <div className="font-semibold text-surface-900">{cat.name}</div>
              </div>
            </td>
            <td className="px-6 py-4 text-sm text-surface-600 max-w-xs truncate">
              {cat.description || "No description provided"}
            </td>
            <td className="px-6 py-4 text-center">
              <button
                onClick={() => handleViewQuizzes(cat)}
                className="inline-flex items-center gap-1.5 px-3 py-1 rounded-xl text-xs font-semibold bg-surface-100 text-surface-700 hover:bg-brand-50 hover:text-brand-700 transition-colors cursor-pointer"
              >
                <BookOpen className="w-3.5 h-3.5" />
                <span>{cat.quizCount || 0} quizzes</span>
              </button>
            </td>
            <td className="px-6 py-4 text-sm text-surface-500 whitespace-nowrap">
              {formatDate(cat.createdAt)}
            </td>
            <td className="px-6 py-4 text-right whitespace-nowrap">
              <div className="flex items-center justify-end gap-1.5">
                <Button
                  variant="ghost"
                  size="sm"
                  icon={<Edit2 className="w-4 h-4 text-surface-600" />}
                  onClick={() => handleOpenEdit(cat)}
                >
                  Edit
                </Button>
                <Button
                  variant="ghost"
                  size="sm"
                  className="text-rose-600 hover:text-rose-700 hover:bg-rose-50"
                  icon={<Trash2 className="w-4 h-4" />}
                  onClick={() => setDeleteDialog({ isOpen: true, category: cat })}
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
        onPageChange={(newPage) => fetchCategories(newPage)}
      />

      {/* Add / Edit Category Modal */}
      <Modal
        isOpen={formModal.isOpen}
        onClose={() => setFormModal({ isOpen: false, category: null })}
        title={formModal.category ? "Edit Category" : "Add New Category"}
        subtitle="Categories group related assessments and appear in student discovery."
      >
        <form onSubmit={handleSubmit(handleFormSubmit)} className="space-y-4">
          <Input
            label="Category Name"
            placeholder="e.g. Computer Science, JavaScript, Data Structures"
            error={errors.name?.message}
            required
            {...register("name", {
              required: "Category name is required",
              minLength: { value: 2, message: "Name must be at least 2 characters" },
              maxLength: { value: 50, message: "Name cannot exceed 50 characters" },
            })}
          />

          <div className="space-y-1.5">
            <label className="block text-sm font-medium text-surface-700">
              Description (Optional)
            </label>
            <textarea
              rows={3}
              placeholder="Brief overview of topics covered in this category..."
              className="block w-full rounded-xl border border-surface-200 bg-white p-3 text-surface-900 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
              {...register("description", {
                maxLength: { value: 255, message: "Description cannot exceed 255 characters" },
              })}
            />
            {errors.description && (
              <p className="text-xs font-medium text-rose-600">{errors.description.message}</p>
            )}
          </div>

          <div className="mt-6 flex justify-end gap-3 pt-4 border-t border-surface-100">
            <Button
              variant="outline"
              size="md"
              onClick={() => setFormModal({ isOpen: false, category: null })}
              disabled={submitting}
            >
              Cancel
            </Button>
            <Button type="submit" variant="primary" size="md" isLoading={submitting}>
              {formModal.category ? "Update Category" : "Create Category"}
            </Button>
          </div>
        </form>
      </Modal>

      {/* View Quizzes in Category Modal */}
      <Modal
        isOpen={quizzesModal.isOpen}
        onClose={() => setQuizzesModal({ isOpen: false, category: null, quizzes: [], loading: false })}
        title={`Quizzes in ${quizzesModal.category?.name}`}
        subtitle="All assessments associated with this category."
        size="lg"
      >
        {quizzesModal.loading ? (
          <div className="py-8">
            <LoadingSpinner size="md" text="Loading quizzes..." />
          </div>
        ) : quizzesModal.quizzes.length === 0 ? (
          <div className="py-6 text-center text-sm text-surface-500">
            No quizzes have been created in this category yet.
          </div>
        ) : (
          <div className="divide-y divide-surface-100 max-h-96 overflow-y-auto">
            {quizzesModal.quizzes.map((q) => (
              <div key={q.id} className="py-3 flex items-center justify-between">
                <div>
                  <h4 className="text-sm font-semibold text-surface-900">{q.title}</h4>
                  <p className="text-xs text-surface-500">
                    {q.totalQuestions || q.questionCount || 0} questions • {formatDurationMinutes(q.duration || q.durationMinutes)} • Passing: {q.passingPercentage}%
                  </p>
                </div>
                <span className="text-xs font-semibold px-2.5 py-1 rounded-lg bg-surface-100 text-surface-700">
                  {q.difficulty}
                </span>
              </div>
            ))}
          </div>
        )}
      </Modal>

      {/* Delete Confirmation Dialog */}
      <ConfirmationDialog
        isOpen={deleteDialog.isOpen}
        onClose={() => setDeleteDialog({ isOpen: false, category: null })}
        onConfirm={handleDeleteCategory}
        isLoading={submitting}
        title="Delete Category"
        message={`Are you sure you want to delete the category "${deleteDialog.category?.name}"? You cannot delete categories that contain existing quizzes.`}
        confirmText="Delete Category"
        isDanger={true}
      />
    </div>
  );
};

export default AdminCategoriesPage;
