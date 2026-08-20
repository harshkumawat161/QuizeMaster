import React, { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { useForm } from "react-hook-form";
import { Lock, Mail, ArrowRight, ShieldCheck } from "lucide-react";
import { useAuth } from "../../hooks/useAuth";
import { useToast } from "../../hooks/useToast";
import Input from "../../components/common/Input";
import Button from "../../components/common/Button";

const LoginPage = () => {
  const { login } = useAuth();
  const { success, error: toastError } = useToast();
  const navigate = useNavigate();
  const location = useLocation();
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    setValue,
    formState: { errors },
  } = useForm({
    defaultValues: {
      email: "",
      password: "",
    },
  });

  const onSubmit = async (data) => {
    setIsLoading(true);
    try {
      const authUser = await login(data);
      success(`Welcome back, ${authUser.name}!`);

      const destination =
        location.state?.from?.pathname ||
        (authUser.role === "ADMIN" ? "/admin/dashboard" : "/student/dashboard");

      navigate(destination, { replace: true });
    } catch (err) {
      toastError(err.message || "Failed to sign in. Please verify your credentials.");
    } finally {
      setIsLoading(false);
    }
  };

  const handleFillDemo = (email, password) => {
    setValue("email", email);
    setValue("password", password);
  };

  return (
    <div className="min-h-screen bg-surface-50 flex flex-col justify-center py-12 sm:px-6 lg:px-8">
      <div className="sm:mx-auto sm:w-full sm:max-w-md">
        <div className="flex justify-center">
          <div className="h-12 w-12 rounded-2xl bg-brand-600 flex items-center justify-center text-white font-bold text-2xl shadow-soft">
            Q
          </div>
        </div>
        <h2 className="mt-4 text-center text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Sign in to QuizMaster
        </h2>
        <p className="mt-1 text-center text-sm text-surface-500">
          Or{" "}
          <Link
            to="/register"
            className="font-medium text-brand-600 hover:text-brand-500 transition-colors"
          >
            create a new student account
          </Link>
        </p>
      </div>

      <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md px-4 sm:px-0">
        <div className="bg-white py-8 px-6 sm:px-10 shadow-soft rounded-3xl border border-surface-200/80">
          <form className="space-y-5" onSubmit={handleSubmit(onSubmit)}>
            <Input
              label="Email Address"
              type="email"
              placeholder="you@example.com"
              icon={<Mail className="w-4 h-4" />}
              error={errors.email?.message}
              required
              {...register("email", {
                required: "Email is required",
                pattern: {
                  value: /\S+@\S+\.\S+/,
                  message: "Please enter a valid email address",
                },
              })}
            />

            <Input
              label="Password"
              type="password"
              placeholder="••••••••"
              icon={<Lock className="w-4 h-4" />}
              error={errors.password?.message}
              required
              {...register("password", {
                required: "Password is required",
              })}
            />

            <Button
              type="submit"
              variant="primary"
              size="lg"
              className="w-full mt-2"
              isLoading={isLoading}
            >
              <span className="flex items-center justify-center gap-2">
                Sign In
                <ArrowRight className="w-4 h-4" />
              </span>
            </Button>
          </form>

          {/* Quick Demo Credentials for Fast Evaluation */}
          <div className="mt-6 pt-6 border-t border-surface-100">
            <p className="text-xs font-semibold uppercase tracking-wider text-surface-400 mb-2.5 flex items-center gap-1.5">
              <ShieldCheck className="w-3.5 h-3.5 text-brand-500" />
              Quick Demo Access
            </p>
            <div className="grid grid-cols-2 gap-2 text-xs">
              <button
                type="button"
                onClick={() => handleFillDemo("admin@quizmaster.com", "Admin@123")}
                className="p-2 rounded-xl border border-surface-200 bg-surface-50 hover:bg-surface-100 text-left transition-colors"
              >
                <div className="font-semibold text-surface-800">Admin Account</div>
                <div className="text-[11px] text-surface-500">admin@quizmaster.com</div>
              </button>
              <button
                type="button"
                onClick={() => handleFillDemo("student@example.com", "Student@123")}
                className="p-2 rounded-xl border border-surface-200 bg-surface-50 hover:bg-surface-100 text-left transition-colors"
              >
                <div className="font-semibold text-surface-800">Student Account</div>
                <div className="text-[11px] text-surface-500">student@example.com</div>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;
