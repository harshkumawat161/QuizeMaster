import React, { useEffect, useState, useCallback } from "react";
import { Trophy, Medal, Award, Filter, BookOpen } from "lucide-react";
import { leaderboardService } from "../../services/leaderboardService";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Pagination from "../../components/common/Pagination";
import Select from "../../components/common/Select";

const AdminLeaderboardPage = () => {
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
    <div className="space-y-6">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Competitive Leaderboards
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          Ranked student rankings calculated server-side across Overall, Weekly, Monthly, and Category scopes.
        </p>
      </div>

      {/* Filter Tabs */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex flex-col sm:flex-row items-center justify-between gap-4">
        <div className="flex items-center gap-2 p-1 bg-surface-100/70 rounded-xl w-full sm:w-auto">
          {["OVERALL", "WEEKLY", "MONTHLY", "CATEGORY"].map((t) => (
            <button
              key={t}
              onClick={() => {
                setType(t);
                if (t !== "CATEGORY") setCategoryId("");
              }}
              className={`flex-1 sm:flex-none px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                type === t ? "bg-white text-brand-700 shadow-sm" : "text-surface-600 hover:text-surface-900"
              }`}
            >
              {t.charAt(0) + t.slice(1).toLowerCase()}
            </button>
          ))}
        </div>

        {type === "CATEGORY" && (
          <div className="w-full sm:w-48">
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
        emptyTitle="No leaderboard rankings found"
        emptyDescription="Rankings will appear once students complete and submit quizzes in this timeframe."
      >
        {leaderboard.map((entry) => {
          let rankBadge = (
            <span className="font-bold text-surface-700 text-sm">#{entry.rank}</span>
          );
          if (entry.rank === 1) {
            rankBadge = (
              <span className="inline-flex items-center justify-center h-7 w-7 rounded-full bg-amber-100 text-amber-700 font-bold text-xs">
                🥇
              </span>
            );
          } else if (entry.rank === 2) {
            rankBadge = (
              <span className="inline-flex items-center justify-center h-7 w-7 rounded-full bg-slate-100 text-slate-700 font-bold text-xs">
                🥈
              </span>
            );
          } else if (entry.rank === 3) {
            rankBadge = (
              <span className="inline-flex items-center justify-center h-7 w-7 rounded-full bg-amber-50 text-amber-800 font-bold text-xs">
                🥉
              </span>
            );
          }

          return (
            <tr key={entry.rank} className="hover:bg-surface-50/70 transition-colors">
              <td className="px-6 py-4 text-center">{rankBadge}</td>
              <td className="px-6 py-4 font-semibold text-surface-900">{entry.studentName}</td>
              <td className="px-6 py-4 text-center">
                <span className="font-bold text-brand-600 text-base">
                  {entry.averageScore ? entry.averageScore.toFixed(1) : 0}%
                </span>
              </td>
              <td className="px-6 py-4 text-center text-sm font-medium text-surface-700">
                {entry.quizzesCompleted} completed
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

export default AdminLeaderboardPage;
