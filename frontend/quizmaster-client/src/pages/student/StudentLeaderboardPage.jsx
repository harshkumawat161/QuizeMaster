import React, { useEffect, useState, useCallback } from "react";
import { Trophy, Medal, Award, Filter, User } from "lucide-react";
import { useAuth } from "../../hooks/useAuth";
import { leaderboardService } from "../../services/leaderboardService";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Pagination from "../../components/common/Pagination";
import Select from "../../components/common/Select";

const StudentLeaderboardPage = () => {
  const { user } = useAuth();
  const { error: toastError } = useToast();

  const [leaderboard, setLeaderboard] = useState([]);
  const [categories, setCategories] = useState([]);
  const [type, setType] = useState("OVERALL");
  const [categoryId, setCategoryId] = useState("");
  const [pageData, setPageData] = useState({ page: 0, size: 10, totalPages: 1, totalElements: 0 });
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    adminService.getAllCategoriesList().then((res) => setCategories(res || []));
  }, []);

  const fetchLeaderboard = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const params = {
        type,
        categoryId: categoryId || undefined,
        page,
        size: pageData.size,
      };
      const response = await leaderboardService.getLeaderboard(params);
      setLeaderboard(response.content || []);
      setPageData({
        page: response.page,
        size: response.size,
        totalPages: response.totalPages,
        totalElements: response.totalElements,
      });
    } catch (err) {
      toastError(err.message || "Failed to load leaderboard.");
    } finally {
      setLoading(false);
    }
  }, [type, categoryId, pageData.size, toastError]);

  useEffect(() => {
    fetchLeaderboard(0);
  }, [fetchLeaderboard]);

  const headers = [
    { label: "Rank", align: "center", className: "w-20" },
    { label: "Student" },
    { label: "Average Score", align: "center" },
    { label: "Quizzes Completed", align: "center" },
  ];

  return (
    <div className="space-y-6 pb-12">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Competitive Leaderboards
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          Climb the global ranks by scoring high and completing more assessments.
        </p>
      </div>

      {/* Scope Selector */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-2 p-1 bg-surface-100/70 rounded-xl w-full sm:w-auto">
          {["OVERALL", "WEEKLY", "MONTHLY", "CATEGORY"].map((t) => (
            <button
              key={t}
              onClick={() => {
                setType(t);
                if (t !== "CATEGORY") setCategoryId("");
              }}
              className={`flex-1 sm:flex-none px-4 py-2 rounded-lg text-xs font-bold transition-all ${
                type === t ? "bg-white text-brand-700 shadow-sm" : "text-surface-600 hover:text-surface-900"
              }`}
            >
              {t.charAt(0) + t.slice(1).toLowerCase()}
            </button>
          ))}
        </div>

        {type === "CATEGORY" && (
          <div className="w-full sm:w-56">
            <Select
              placeholder="Select Category"
              value={categoryId}
              onChange={(e) => setCategoryId(e.target.value)}
              options={categories.map((c) => ({ value: c.id, label: c.name }))}
            />
          </div>
        )}
      </div>

      {/* Leaderboard Table */}
      <Table
        headers={headers}
        isLoading={loading}
        isEmpty={!loading && leaderboard.length === 0}
        emptyTitle="No rankings in this period"
        emptyDescription="Be the first to complete a quiz in this timeframe to take the #1 spot!"
      >
        {leaderboard.map((entry) => {
          const isCurrentUser = user?.name === entry.studentName;

          let rankBadge = (
            <span className="font-bold text-surface-700 text-sm">#{entry.rank}</span>
          );
          if (entry.rank === 1) {
            rankBadge = <span className="text-xl">🥇</span>;
          } else if (entry.rank === 2) {
            rankBadge = <span className="text-xl">🥈</span>;
          } else if (entry.rank === 3) {
            rankBadge = <span className="text-xl">🥉</span>;
          }

          return (
            <tr
              key={entry.rank}
              className={`transition-colors ${
                isCurrentUser
                  ? "bg-brand-50/70 hover:bg-brand-50 border-l-4 border-l-brand-600"
                  : "hover:bg-surface-50/70"
              }`}
            >
              <td className="px-6 py-4 text-center">{rankBadge}</td>
              <td className="px-6 py-4">
                <div className="flex items-center gap-3">
                  <div
                    className={`h-8 w-8 rounded-xl flex items-center justify-center font-bold text-xs ${
                      isCurrentUser
                        ? "bg-brand-600 text-white"
                        : "bg-surface-100 text-surface-700"
                    }`}
                  >
                    {entry.studentName?.charAt(0)?.toUpperCase()}
                  </div>
                  <div>
                    <span className="font-semibold text-surface-900">
                      {entry.studentName}
                    </span>
                    {isCurrentUser && (
                      <span className="ml-2 text-[11px] font-bold text-brand-700 bg-brand-100/80 px-2 py-0.5 rounded-full">
                        You
                      </span>
                    )}
                  </div>
                </div>
              </td>
              <td className="px-6 py-4 text-center">
                <span className="font-bold text-brand-600 text-base">
                  {entry.averageScore ? entry.averageScore.toFixed(1) : 0}%
                </span>
              </td>
              <td className="px-6 py-4 text-center text-sm font-semibold text-surface-700">
                {entry.quizzesCompleted}
              </td>
            </tr>
          );
        })}
      </Table>

      <Pagination
        currentPage={pageData.page}
        totalPages={pageData.totalPages}
        totalElements={pageData.totalElements}
        pageSize={pageData.size}
        onPageChange={(p) => fetchLeaderboard(p)}
      />
    </div>
  );
};

export default StudentLeaderboardPage;
