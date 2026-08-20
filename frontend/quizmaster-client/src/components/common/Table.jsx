import React from "react";
import { cn } from "../../utils/helpers";
import LoadingSpinner from "./LoadingSpinner";
import EmptyState from "./EmptyState";

const Table = ({
  headers = [],
  children,
  isLoading = false,
  isEmpty = false,
  emptyTitle = "No data found",
  emptyDescription = "There are no records to display at this time.",
  className,
}) => {
  return (
    <div className={cn("overflow-hidden rounded-2xl border border-surface-200 bg-white shadow-sm", className)}>
      <div className="overflow-x-auto">
        <table className="min-w-full divide-y divide-surface-200 text-left text-sm">
          <thead className="bg-surface-50 text-xs font-semibold uppercase tracking-wider text-surface-500">
            <tr>
              {headers.map((header, idx) => (
                <th
                  key={idx}
                  scope="col"
                  className={cn(
                    "px-6 py-3.5 whitespace-nowrap",
                    header.align === "right" ? "text-right" : header.align === "center" ? "text-center" : "text-left",
                    header.className
                  )}
                >
                  {typeof header === "string" ? header : header.label}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="divide-y divide-surface-100 bg-white">
            {isLoading ? (
              <tr>
                <td colSpan={headers.length || 1} className="py-12 text-center">
                  <LoadingSpinner size="md" text="Loading records..." />
                </td>
              </tr>
            ) : isEmpty ? (
              <tr>
                <td colSpan={headers.length || 1} className="py-12">
                  <EmptyState title={emptyTitle} description={emptyDescription} />
                </td>
              </tr>
            ) : (
              children
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default Table;
