import React, { useEffect, useState, useCallback } from "react";
import { Link } from "react-router-dom";
import { Search, UserCheck, UserX, Trash2, Eye, Shield, Filter } from "lucide-react";
import { adminService } from "../../services/adminService";
import { useToast } from "../../hooks/useToast";
import Table from "../../components/common/Table";
import Pagination from "../../components/common/Pagination";
import Input from "../../components/common/Input";
import Select from "../../components/common/Select";
import Button from "../../components/common/Button";
import ConfirmationDialog from "../../components/common/ConfirmationDialog";
import { formatDate, getStatusColor } from "../../utils/formatters";

const AdminUsersPage = () => {
  const { success, error: toastError } = useToast();
  const [users, setUsers] = useState([]);
  const [pageData, setPageData] = useState({
    page: 0,
    size: 10,
    totalPages: 1,
    totalElements: 0,
  });
  const [search, setSearch] = useState("");
  const [roleFilter, setRoleFilter] = useState("");
  const [statusFilter, setStatusFilter] = useState("");
  const [loading, setLoading] = useState(true);

  // Dialog states
  const [statusDialog, setStatusDialog] = useState({ isOpen: false, user: null, newStatus: null });
  const [deleteDialog, setDeleteDialog] = useState({ isOpen: false, user: null });
  const [actionLoading, setActionLoading] = useState(false);

  const fetchUsers = useCallback(async (page = 0) => {
    setLoading(true);
    try {
      const params = {
        page,
        size: pageData.size,
        search: search || undefined,
        role: roleFilter || undefined,
        status: statusFilter || undefined,
      };
      const response = await adminService.getUsers(params);
      setUsers(response.content || []);
      setPageData({
        page: response.page,
        size: response.size,
        totalPages: response.totalPages,
        totalElements: response.totalElements,
      });
    } catch (err) {
      toastError(err.message || "Failed to load users list.");
    } finally {
      setLoading(false);
    }
  }, [pageData.size, search, roleFilter, statusFilter, toastError]);

  useEffect(() => {
    fetchUsers(0);
  }, [fetchUsers]);

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    fetchUsers(0);
  };

  const handleStatusUpdate = async () => {
    if (!statusDialog.user) return;
    setActionLoading(true);
    try {
      await adminService.updateUserStatus(statusDialog.user.id, statusDialog.newStatus);
      success(`User status updated to ${statusDialog.newStatus}.`);
      setStatusDialog({ isOpen: false, user: null, newStatus: null });
      fetchUsers(pageData.page);
    } catch (err) {
      toastError(err.message || "Failed to update user status.");
    } finally {
      setActionLoading(false);
    }
  };

  const handleDeleteUser = async () => {
    if (!deleteDialog.user) return;
    setActionLoading(true);
    try {
      await adminService.deleteUser(deleteDialog.user.id);
      success("User account deleted successfully.");
      setDeleteDialog({ isOpen: false, user: null });
      fetchUsers(pageData.page);
    } catch (err) {
      toastError(err.message || "Failed to delete user account.");
    } finally {
      setActionLoading(false);
    }
  };

  const headers = [
    { label: "User", className: "w-1/3" },
    { label: "Role" },
    { label: "Status" },
    { label: "Registered" },
    { label: "Actions", align: "right" },
  ];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
            User Management
          </h1>
          <p className="mt-1 text-sm text-surface-500">
            View registered students, manage account statuses, and inspect assessment histories.
          </p>
        </div>
      </div>

      {/* Filters Bar */}
      <div className="bg-white p-4 rounded-2xl border border-surface-200 shadow-sm flex flex-col md:flex-row items-center gap-3">
        <form onSubmit={handleSearchSubmit} className="flex-1 w-full flex items-center gap-2">
          <Input
            placeholder="Search by student name or email..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            icon={<Search className="w-4 h-4" />}
            className="w-full"
          />
          <Button type="submit" variant="secondary" size="md">
            Search
          </Button>
        </form>

        <div className="flex items-center gap-2.5 w-full md:w-auto">
          <Select
            placeholder="All Roles"
            value={roleFilter}
            onChange={(e) => setRoleFilter(e.target.value)}
            className="w-full md:w-36"
            options={[
              { value: "", label: "All Roles" },
              { value: "STUDENT", label: "Student" },
              { value: "ADMIN", label: "Admin" },
            ]}
          />
          <Select
            placeholder="All Statuses"
            value={statusFilter}
            onChange={(e) => setStatusFilter(e.target.value)}
            className="w-full md:w-36"
            options={[
              { value: "", label: "All Statuses" },
              { value: "ACTIVE", label: "Active" },
              { value: "INACTIVE", label: "Inactive" },
            ]}
          />
        </div>
      </div>

      {/* Table */}
      <Table
        headers={headers}
        isLoading={loading}
        isEmpty={!loading && users.length === 0}
        emptyTitle="No users found"
        emptyDescription="Try adjusting your search criteria or role filters."
      >
        {users.map((u) => (
          <tr key={u.id} className="hover:bg-surface-50/70 transition-colors">
            <td className="px-6 py-4">
              <div className="flex items-center gap-3">
                <div className="h-9 w-9 rounded-xl bg-brand-100 text-brand-700 font-bold flex items-center justify-center text-sm">
                  {u.name?.charAt(0)?.toUpperCase()}
                </div>
                <div>
                  <div className="font-semibold text-surface-900">{u.name}</div>
                  <div className="text-xs text-surface-500">{u.email}</div>
                </div>
              </div>
            </td>
            <td className="px-6 py-4 whitespace-nowrap">
              <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-lg text-xs font-semibold bg-surface-100 text-surface-700 border border-surface-200">
                {u.role === "ADMIN" && <Shield className="w-3 h-3 text-brand-600" />}
                {u.role}
              </span>
            </td>
            <td className="px-6 py-4 whitespace-nowrap">
              <span
                className={`inline-flex items-center px-2.5 py-1 rounded-lg text-xs font-semibold border ${getStatusColor(
                  u.status
                )}`}
              >
                {u.status}
              </span>
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-sm text-surface-500">
              {formatDate(u.createdAt)}
            </td>
            <td className="px-6 py-4 whitespace-nowrap text-right text-sm">
              <div className="flex items-center justify-end gap-1.5">
                <Link to={`/admin/users/${u.id}`}>
                  <Button variant="ghost" size="sm" icon={<Eye className="w-4 h-4" />}>
                    View
                  </Button>
                </Link>
                {u.status === "ACTIVE" ? (
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-amber-600 hover:text-amber-700 hover:bg-amber-50"
                    icon={<UserX className="w-4 h-4" />}
                    onClick={() =>
                      setStatusDialog({ isOpen: true, user: u, newStatus: "INACTIVE" })
                    }
                  >
                    Deactivate
                  </Button>
                ) : (
                  <Button
                    variant="ghost"
                    size="sm"
                    className="text-emerald-600 hover:text-emerald-700 hover:bg-emerald-50"
                    icon={<UserCheck className="w-4 h-4" />}
                    onClick={() =>
                      setStatusDialog({ isOpen: true, user: u, newStatus: "ACTIVE" })
                    }
                  >
                    Activate
                  </Button>
                )}
                <Button
                  variant="ghost"
                  size="sm"
                  className="text-rose-600 hover:text-rose-700 hover:bg-rose-50"
                  icon={<Trash2 className="w-4 h-4" />}
                  onClick={() => setDeleteDialog({ isOpen: true, user: u })}
                >
                  Delete
                </Button>
              </div>
            </td>
          </tr>
        ))}
      </Table>

      {/* Pagination */}
      <Pagination
        currentPage={pageData.page}
        totalPages={pageData.totalPages}
        totalElements={pageData.totalElements}
        pageSize={pageData.size}
        onPageChange={(newPage) => fetchUsers(newPage)}
      />

      {/* Status Confirmation Modal */}
      <ConfirmationDialog
        isOpen={statusDialog.isOpen}
        onClose={() => setStatusDialog({ isOpen: false, user: null, newStatus: null })}
        onConfirm={handleStatusUpdate}
        isLoading={actionLoading}
        title={`${statusDialog.newStatus === "ACTIVE" ? "Activate" : "Deactivate"} User Account`}
        message={`Are you sure you want to set ${statusDialog.user?.name}'s account status to ${statusDialog.newStatus}?`}
        confirmText={statusDialog.newStatus === "ACTIVE" ? "Activate Account" : "Deactivate Account"}
        isDanger={statusDialog.newStatus === "INACTIVE"}
      />

      {/* Delete Confirmation Modal */}
      <ConfirmationDialog
        isOpen={deleteDialog.isOpen}
        onClose={() => setDeleteDialog({ isOpen: false, user: null })}
        onConfirm={handleDeleteUser}
        isLoading={actionLoading}
        title="Delete User Account"
        message={`Are you sure you want to permanently delete ${deleteDialog.user?.name}'s account and records? This action cannot be undone.`}
        confirmText="Delete User"
        isDanger={true}
      />
    </div>
  );
};

export default AdminUsersPage;
