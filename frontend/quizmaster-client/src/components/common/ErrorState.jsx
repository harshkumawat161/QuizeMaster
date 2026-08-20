import React from "react";
import { AlertCircle, RefreshCw } from "lucide-react";
import Button from "./Button";
import { cn } from "../../utils/helpers";

const ErrorState = ({
  title = "Failed to load data",
  message = "An error occurred while connecting to the server. Please verify the backend is running.",
  onRetry,
  className,
}) => {
  return (
    <div
      className={cn(
        "flex flex-col items-center justify-center p-8 sm:p-12 text-center rounded-2xl border border-rose-200 bg-rose-50/50",
        className
      )}
    >
      <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-rose-100 text-rose-600 mb-4">
        <AlertCircle className="h-7 w-7" />
      </div>
      <h3 className="text-base font-semibold text-rose-900">{title}</h3>
      <p className="mt-1 text-sm text-rose-700 max-w-md">{message}</p>
      {onRetry && (
        <div className="mt-5">
          <Button
            variant="outline"
            size="sm"
            onClick={onRetry}
            icon={<RefreshCw className="w-4 h-4" />}
            className="border-rose-300 text-rose-800 hover:bg-rose-100"
          >
            Retry Request
          </Button>
        </div>
      )}
    </div>
  );
};

export default ErrorState;
