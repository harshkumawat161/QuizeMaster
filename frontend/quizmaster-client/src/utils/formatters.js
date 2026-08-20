export function formatDate(dateString) {
  if (!dateString) return "N/A";
  const date = new Date(dateString);
  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
    year: "numeric",
  }).format(date);
}

export function formatDateTime(dateString) {
  if (!dateString) return "N/A";
  const date = new Date(dateString);
  return new Intl.DateTimeFormat("en-US", {
    month: "short",
    day: "numeric",
    year: "numeric",
    hour: "numeric",
    minute: "2-digit",
  }).format(date);
}

export function formatSecondsToTime(totalSeconds) {
  if (totalSeconds == null || totalSeconds < 0) return "00:00";
  const minutes = Math.floor(totalSeconds / 60);
  const seconds = totalSeconds % 60;
  return `${minutes.toString().padStart(2, "0")}:${seconds.toString().padStart(2, "0")}`;
}

export function formatDurationMinutes(minutes) {
  if (!minutes) return "0 mins";
  if (minutes < 60) return `${minutes} mins`;
  const hrs = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return mins > 0 ? `${hrs}h ${mins}m` : `${hrs}h`;
}

export function getDifficultyColor(difficulty) {
  switch (difficulty?.toUpperCase()) {
    case "EASY":
      return "bg-emerald-50 text-emerald-700 border-emerald-200 ring-emerald-600/10";
    case "MEDIUM":
      return "bg-amber-50 text-amber-700 border-amber-200 ring-amber-600/10";
    case "HARD":
      return "bg-rose-50 text-rose-700 border-rose-200 ring-rose-600/10";
    default:
      return "bg-surface-100 text-surface-700 border-surface-200";
  }
}

export function getStatusColor(status) {
  switch (status?.toUpperCase()) {
    case "PUBLISHED":
    case "ACTIVE":
    case "PASSED":
    case "COMPLETED":
      return "bg-emerald-50 text-emerald-700 border-emerald-200 ring-emerald-600/10";
    case "DRAFT":
    case "IN_PROGRESS":
      return "bg-blue-50 text-blue-700 border-blue-200 ring-blue-600/10";
    case "UNPUBLISHED":
    case "INACTIVE":
    case "FAILED":
      return "bg-rose-50 text-rose-700 border-rose-200 ring-rose-600/10";
    case "TIME_EXPIRED":
      return "bg-amber-50 text-amber-700 border-amber-200 ring-amber-600/10";
    default:
      return "bg-surface-100 text-surface-700 border-surface-200";
  }
}
