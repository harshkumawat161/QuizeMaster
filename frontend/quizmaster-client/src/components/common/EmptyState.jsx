import React from "react";
import { Inbox } from "lucide-react";
import { cn } from "../../utils/helpers";

const EmptyState = ({
  icon,
  title = "No items available",
  description = "Get started by adding your first item or adjust your search filters.",
  action,
  className,
}) => {
  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center p-8 sm:p-12 text-center rounded-2xl border-2 border-dashed border-surface-200 bg-surface-50/50",
        className
      )}
    >
      <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-white shadow-soft text-surface-400 mb-4 border border-surface-100">
        {icon || <Inbox className="h-7 w-7 text-surface-400" />}
      </div>
      <h3 className="text-base font-semibold text-surface-900">{title}</h3>
      {description && (
        <p className="mt-1 text-sm text-surface-500 max-w-sm">{description}</p>
      )}
      {action && <div className="mt-5">{action}</div>}
    </div>
  );
};

export default EmptyState;
