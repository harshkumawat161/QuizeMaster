import React, { useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { cn } from "../../utils/helpers";

const Input = React.forwardRef(
  (
    {
      label,
      error,
      helperText,
      icon,
      type = "text",
      className,
      id,
      name,
      required,
      ...props
    },
    ref
  ) => {
    const [showPassword, setShowPassword] = useState(false);
    const inputId = id || name;
    const isPassword = type === "password";
    const computedType = isPassword ? (showPassword ? "text" : "password") : type;

    return (
      <div className="w-full space-y-1.5">
        {label && (
          <label
            htmlFor={inputId}
            className="block text-sm font-medium text-surface-700 select-none"
          >
            {label} {required && <span className="text-rose-500">*</span>}
          </label>
        )}
        <div className="relative rounded-xl">
          {icon && (
            <div className="absolute inset-y-0 left-0 pl-3.5 flex items-center pointer-events-none text-surface-400">
              {icon}
            </div>
          )}
          <input
            ref={ref}
            id={inputId}
            name={name}
            type={computedType}
            className={cn(
              "block w-full rounded-xl border bg-white text-surface-900 text-sm transition-all duration-200",
              "placeholder:text-surface-400 focus:outline-none focus:ring-2",
              icon ? "pl-10" : "pl-3.5",
              isPassword ? "pr-10" : "pr-3.5",
              "py-2.5",
              error
                ? "border-rose-300 text-rose-900 focus:border-rose-500 focus:ring-rose-500/20"
                : "border-surface-200 hover:border-surface-300 focus:border-brand-500 focus:ring-brand-500/20",
              className
            )}
            {...props}
          />
          {isPassword && (
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="absolute inset-y-0 right-0 pr-3.5 flex items-center text-surface-400 hover:text-surface-600 focus:outline-none"
            >
              {showPassword ? (
                <EyeOff className="w-4 h-4" />
              ) : (
                <Eye className="w-4 h-4" />
              )}
            </button>
          )}
        </div>
        {error && <p className="text-xs font-medium text-rose-600">{error}</p>}
        {helperText && !error && (
          <p className="text-xs text-surface-500">{helperText}</p>
        )}
      </div>
    );
  }
);

Input.displayName = "Input";
export default Input;
