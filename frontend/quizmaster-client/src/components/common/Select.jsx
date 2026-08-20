import React from "react";
import { ChevronDown } from "lucide-react";
import { cn } from "../../utils/helpers";

const Select = React.forwardRef(
  (
    {
      label,
      error,
      helperText,
      options = [],
      placeholder = "Select an option",
      className,
      id,
      name,
      required,
      children,
      ...props
    },
    ref
  ) => {
    const selectId = id || name;

    return (
      <div className="w-full space-y-1.5">
        {label && (
          <label
            htmlFor={selectId}
            className="block text-sm font-medium text-surface-700 select-none"
          >
            {label} {required && <span className="text-rose-500">*</span>}
          </label>
        )}
        <div className="relative">
          <select
            ref={ref}
            id={selectId}
            name={name}
            className={cn(
              "block w-full appearance-none rounded-xl border bg-white py-2.5 pl-3.5 pr-10 text-surface-900 text-sm transition-all duration-200",
              "focus:outline-none focus:ring-2",
              error
                ? "border-rose-300 text-rose-900 focus:border-rose-500 focus:ring-rose-500/20"
                : "border-surface-200 hover:border-surface-300 focus:border-brand-500 focus:ring-brand-500/20",
              className
            )}
            {...props}
          >
            {placeholder && (
              <option value="" disabled>
                {placeholder}
              </option>
            )}
            {children ||
              options.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
          </select>
          <div className="absolute inset-y-0 right-0 flex items-center pr-3.5 pointer-events-none text-surface-400">
            <ChevronDown className="w-4 h-4" />
          </div>
        </div>
        {error && <p className="text-xs font-medium text-rose-600">{error}</p>}
        {helperText && !error && (
          <p className="text-xs text-surface-500">{helperText}</p>
        )}
      </div>
    );
  }
);

Select.displayName = "Select";
export default Select;
