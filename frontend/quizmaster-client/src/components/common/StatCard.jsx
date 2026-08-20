import React from "react";
import { cn } from "../../utils/helpers";

const StatCard = ({
  title,
  value,
  subtitle,
  icon,
  trend,
  color = "brand",
  className,
}) => {
  const colorSchemes = {
    brand: "bg-brand-50 text-brand-600 border-brand-100",
    emerald: "bg-emerald-50 text-emerald-600 border-emerald-100",
    amber: "bg-amber-50 text-amber-600 border-amber-100",
    rose: "bg-rose-50 text-rose-600 border-rose-100",
    blue: "bg-blue-50 text-blue-600 border-blue-100",
    purple: "bg-purple-50 text-purple-600 border-purple-100",
  };

  return (
    <div
      className={cn(
        "relative overflow-hidden rounded-2xl bg-white p-6 shadow-sm border border-surface-200/80 transition-all hover:shadow-md",
        className
      )}
    >
      <div className="flex items-center justify-between">
        <div>
          <p className="text-xs font-semibold uppercase tracking-wider text-surface-500">
            {title}
          </p>
          <p className="mt-2 text-3xl font-bold tracking-tight text-surface-900">
            {value}
          </p>
        </div>
        {icon && (
          <div
            className={cn(
              "flex h-12 w-12 items-center justify-center rounded-2xl border",
              colorSchemes[color] || colorSchemes.brand
            )}
          >
            {icon}
          </div>
        )}
      </div>
      {(subtitle || trend) && (
        <div className="mt-4 flex items-center gap-2 text-xs font-medium">
          {trend && (
            <span
              className={cn(
                "inline-flex items-center px-1.5 py-0.5 rounded font-semibold",
                trend.isPositive
                  ? "bg-emerald-50 text-emerald-700"
                  : "bg-rose-50 text-rose-700"
              )}
            >
              {trend.value}
            </span>
          )}
          {subtitle && <span className="text-surface-500">{subtitle}</span>}
        </div>
      )}
    </div>
  );
};

export default StatCard;
