import React, { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useForm } from "react-hook-form";
import { User, Mail, Lock, ArrowRight } from "lucide-react";
import { useAuth } from "../../hooks/useAuth";
import { useToast } from "../../hooks/useToast";
import Input from "../../components/common/Input";
import Button from "../../components/common/Button";

const RegisterPage = () => {
  const { register: registerAuth } = useAuth();
  const { success, error: toastError } = useToast();
  const navigate = useNavigate();
  const [isLoading, setIsLoading] = useState(false);

  const {
    register,
    handleSubmit,
    watch,
    formState: { errors },
  } = useForm();

  const password = watch("password");

  const onSubmit = async (data) => {
    setIsLoading(true);
    try {
      const authUser = await registerAuth({
        name: data.name,
        email: data.email,
        password: data.password,
      });

      success(`Account created successfully! Welcome, ${authUser.name}`);
      navigate("/student/dashboard", { replace: true });
    } catch (err) {
      toastError(err.message || "Registration failed. Please check the provided information.");
    } finally {
      setIsLoading(false);
    }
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
          Create a Student Account
        </h2>
        <p className="mt-1 text-center text-sm text-surface-500">
          Already have an account?{" "}
          <Link
            to="/login"
            className="font-medium text-brand-600 hover:text-brand-500 transition-colors"
          >
            Sign in here
          </Link>
        </p>
      </div>

      <div className="mt-8 sm:mx-auto sm:w-full sm:max-w-md px-4 sm:px-0">
        <div className="bg-white py-8 px-6 sm:px-10 shadow-soft rounded-3xl border border-surface-200/80">
          <form className="space-y-4" onSubmit={handleSubmit(onSubmit)}>
            <Input
              label="Full Name"
              placeholder="Alex Johnson"
              icon={<User className="w-4 h-4" />}
              error={errors.name?.message}
              required
              {...register("name", {
                required: "Full name is required",
                minLength: {
                  value: 2,
                  message: "Name must be at least 2 characters",
                },
                maxLength: {
                  value: 50,
                  message: "Name cannot exceed 50 characters",
                },
              })}
            />

            <Input
              label="Email Address"
              type="email"
              placeholder="alex@example.com"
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
              placeholder="At least 6 characters"
              icon={<Lock className="w-4 h-4" />}
              error={errors.password?.message}
              required
              {...register("password", {
                required: "Password is required",
                minLength: {
                  value: 6,
                  message: "Password must be at least 6 characters",
                },
              })}
            />

            <Input
              label="Confirm Password"
              type="password"
              placeholder="Re-enter your password"
              icon={<Lock className="w-4 h-4" />}
              error={errors.confirmPassword?.message}
              required
              {...register("confirmPassword", {
                required: "Please confirm your password",
                validate: (value) =>
                  value === password || "Passwords do not match",
              })}
            />

            <Button
              type="submit"
              variant="primary"
              size="lg"
              className="w-full mt-3"
              isLoading={isLoading}
            >
              <span className="flex items-center justify-center gap-2">
                Create Account
                <ArrowRight className="w-4 h-4" />
              </span>
            </Button>
          </form>
        </div>
      </div>
    </div>
  );
};

export default RegisterPage;
