import React from "react";
import { Loader2 } from "lucide-react";
import { cn } from "../../utils/helpers";

const LoadingSpinner = ({ size = "md", text, className }) => {
  const sizes = {
    sm: "w-4 h-4",
    md: "w-6 h-6",
    lg: "w-10 h-10",
    xl: "w-16 h-16",
  };

  return (
    <div className={cn("flex flex-col items-center justify-center p-6 gap-3", className)}>
      <Loader2 className={cn("animate-spin text-brand-600", sizes[size])} />
      {text && <p className="text-sm font-medium text-surface-500 animate-pulse">{text}</p>}
    </div>
  );
};

export default LoadingSpinner;
