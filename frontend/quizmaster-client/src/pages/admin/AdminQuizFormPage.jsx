import React, { useEffect, useState } from "react";
import { useParams, useNavigate, Link } from "react-router-dom";
import { useForm } from "react-hook-form";
import { ArrowLeft, Save } from "lucide-react";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Input from "../../components/common/Input";
import Select from "../../components/common/Select";
import Button from "../../components/common/Button";
import LoadingSpinner from "../../components/common/LoadingSpinner";

const AdminQuizFormPage = () => {
  const { id } = useParams();
  const isEditMode = !!id;
  const navigate = useNavigate();
  const { success, error: toastError } = useToast();

  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(isEditMode);
  const [submitting, setSubmitting] = useState(false);

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors },
  } = useForm({
    defaultValues: {
      title: "",
      description: "",
      categoryId: "",
      difficulty: "MEDIUM",
      duration: 30,
      passingPercentage: 60,
      maxAttempts: 3,
    },
  });

  useEffect(() => {
    const initialize = async () => {
      try {
        const catList = await adminService.getAllCategoriesList();
        setCategories(catList || []);

        if (isEditMode) {
          const quiz = await adminService.getQuizById(id);
          setValue("title", quiz.title);
          setValue("description", quiz.description || "");
          setValue("categoryId", quiz.categoryId || "");
          setValue("difficulty", quiz.difficulty || "MEDIUM");
          setValue("duration", quiz.duration || quiz.durationMinutes || 30);
          setValue("passingPercentage", quiz.passingPercentage);
          setValue("maxAttempts", quiz.maxAttempts);
        }
      } catch (err) {
        toastError(err.message || "Failed to load form data.");
        if (isEditMode) navigate("/admin/quizzes");
      } finally {
        setLoading(false);
      }
    };

    initialize();
  }, [id, isEditMode, navigate, setValue, toastError]);

  const onSubmit = async (data) => {
    setSubmitting(true);
    const payload = {
      title: data.title,
      description: data.description || "",
      categoryId: Number(data.categoryId),
      difficulty: data.difficulty,
      duration: Number(data.duration || data.durationMinutes),
      passingPercentage: Number(data.passingPercentage),
      maxAttempts: Number(data.maxAttempts),
    };

    try {
      if (isEditMode) {
        await adminService.updateQuiz(id, payload);
        success("Quiz updated successfully!");
      } else {
        const created = await adminService.createQuiz(payload);
        success("Quiz created in DRAFT status! Now add questions to your quiz.");
        navigate(`/admin/quizzes/${created.id}/questions`);
        return;
      }
      navigate("/admin/quizzes");
    } catch (err) {
      toastError(err.message || "Failed to save quiz configuration.");
    } finally {
      setSubmitting(false);
    }
  };

  if (loading) {
    return (
      <div className="py-20 flex justify-center">
        <LoadingSpinner size="lg" text="Loading quiz configuration..." />
      </div>
    );
  }

  return (
    <div className="max-w-3xl mx-auto space-y-6">
      {/* Back Button & Title */}
      <div className="flex items-center gap-4">
        <Link to="/admin/quizzes">
          <Button variant="outline" size="sm" icon={<ArrowLeft className="w-4 h-4" />}>
            Back to Quizzes
          </Button>
        </Link>
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            {isEditMode ? "Edit Quiz Settings" : "Create New Assessment"}
          </h1>
          <p className="text-xs text-surface-500">
            {isEditMode
              ? "Update duration, passing percentage, difficulty, and category."
              : "Set up basic quiz properties before configuring question options."}
          </p>
        </div>
      </div>

      {/* Form Card */}
      <div className="bg-white p-6 sm:p-8 rounded-3xl border border-surface-200 shadow-sm">
        <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
          <Input
            label="Quiz Title"
            placeholder="e.g. Spring Boot & JPA Fundamentals"
            error={errors.title?.message}
            required
            {...register("title", {
              required: "Title is required",
              minLength: { value: 3, message: "Title must be at least 3 characters" },
              maxLength: { value: 200, message: "Title cannot exceed 200 characters" },
            })}
          />

          <div className="space-y-1.5">
            <label className="block text-sm font-medium text-surface-700">
              Description (Optional)
            </label>
            <textarea
              rows={3}
              placeholder="Provide a comprehensive summary of topics tested in this quiz..."
              className="block w-full rounded-xl border border-surface-200 bg-white p-3 text-surface-900 text-sm focus:border-brand-500 focus:outline-none focus:ring-2 focus:ring-brand-500/20"
              {...register("description", {
                maxLength: { value: 2000, message: "Description cannot exceed 2000 characters" },
              })}
            />
            {errors.description && (
              <p className="text-xs font-medium text-rose-600">{errors.description.message}</p>
            )}
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-5">
            <Select
              label="Category"
              error={errors.categoryId?.message}
              required
              {...register("categoryId", {
                required: "Please select a category",
              })}
            >
              <option value="">Select Category</option>
              {categories.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </Select>

            <Select
              label="Difficulty Level"
              error={errors.difficulty?.message}
              required
              {...register("difficulty", { required: "Difficulty is required" })}
              options={[
                { value: "EASY", label: "Easy" },
                { value: "MEDIUM", label: "Medium" },
                { value: "HARD", label: "Hard" },
              ]}
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-3 gap-5 pt-2 border-t border-surface-100">
            <Input
              label="Duration (Minutes)"
              type="number"
              placeholder="30"
              error={errors.duration?.message}
              helperText="Between 1 and 300 minutes"
              required
              {...register("duration", {
                required: "Duration is required",
                min: { value: 1, message: "Must be at least 1 minute" },
                max: { value: 300, message: "Cannot exceed 300 minutes" },
              })}
            />

            <Input
              label="Passing Score (%)"
              type="number"
              placeholder="60"
              error={errors.passingPercentage?.message}
              helperText="Between 1% and 100%"
              required
              {...register("passingPercentage", {
                required: "Passing percentage is required",
                min: { value: 1, message: "Minimum is 1%" },
                max: { value: 100, message: "Maximum is 100%" },
              })}
            />

            <Input
              label="Maximum Attempts"
              type="number"
              placeholder="3"
              error={errors.maxAttempts?.message}
              helperText="Allowed per student (1 - 50)"
              required
              {...register("maxAttempts", {
                required: "Max attempts is required",
                min: { value: 1, message: "Minimum 1 attempt" },
                max: { value: 50, message: "Maximum 50 attempts" },
              })}
            />
          </div>

          <div className="flex items-center justify-end gap-3 pt-6 border-t border-surface-100">
            <Link to="/admin/quizzes">
              <Button variant="outline" size="md" disabled={submitting}>
                Cancel
              </Button>
            </Link>
            <Button
              type="submit"
              variant="primary"
              size="md"
              isLoading={submitting}
              icon={<Save className="w-4 h-4" />}
            >
              {isEditMode ? "Save Changes" : "Create & Add Questions"}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default AdminQuizFormPage;
