import React from "react";
import { User, Mail, Shield, CheckCircle2, Calendar, Lock } from "lucide-react";
import { useAuth } from "../../hooks/useAuth";
import { getStatusColor } from "../../utils/formatters";

const StudentProfilePage = () => {
  const { user } = useAuth();

  return (
    <div className="max-w-3xl mx-auto space-y-6 pb-12">
      {/* Header */}
      <div>
        <h1 className="text-2xl font-bold tracking-tight text-surface-900 font-sans">
          Student Profile
        </h1>
        <p className="mt-1 text-sm text-surface-500">
          Your personal account details and authorization permissions.
        </p>
      </div>

      {/* Main Profile Card */}
      <div className="bg-white rounded-3xl p-6 sm:p-8 border border-surface-200 shadow-soft space-y-6">
        <div className="flex items-center gap-5">
          <div className="h-20 w-20 rounded-3xl bg-brand-600 text-white font-bold text-3xl flex items-center justify-center shadow-soft">
            {user?.name?.charAt(0)?.toUpperCase() || "S"}
          </div>
          <div>
            <h2 className="text-xl font-bold text-surface-900">{user?.name}</h2>
            <p className="text-sm text-surface-500">{user?.email}</p>
            <div className="flex items-center gap-2 mt-2">
              <span className="px-2.5 py-0.5 rounded-lg text-xs font-semibold bg-surface-100 text-surface-700 border border-surface-200">
                {user?.role}
              </span>
              <span
                className={`px-2.5 py-0.5 rounded-lg text-xs font-semibold border ${getStatusColor(
                  user?.status
                )}`}
              >
                {user?.status}
              </span>
            </div>
          </div>
        </div>

        {/* Account Details Grid */}
        <div className="pt-6 border-t border-surface-100 grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <User className="w-4 h-4 text-brand-600" />
              <span className="text-xs font-semibold text-surface-500">Full Name</span>
            </div>
            <p className="text-sm font-bold text-surface-900">{user?.name}</p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <Mail className="w-4 h-4 text-brand-600" />
              <span className="text-xs font-semibold text-surface-500">Email Address</span>
            </div>
            <p className="text-sm font-bold text-surface-900">{user?.email}</p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <Shield className="w-4 h-4 text-brand-600" />
              <span className="text-xs font-semibold text-surface-500">Account Authorization</span>
            </div>
            <p className="text-sm font-bold text-surface-900">{user?.role} Access</p>
          </div>

          <div className="p-4 rounded-2xl bg-surface-50 border border-surface-100">
            <div className="flex items-center gap-2 text-surface-400 mb-1">
              <CheckCircle2 className="w-4 h-4 text-emerald-600" />
              <span className="text-xs font-semibold text-surface-500">Account Standing</span>
            </div>
            <p className="text-sm font-bold text-surface-900">{user?.status}</p>
          </div>
        </div>

        {/* Security Notice */}
        <div className="rounded-2xl bg-surface-50 p-4 border border-surface-200/70 text-xs text-surface-600 flex items-start gap-3">
          <Lock className="w-4 h-4 text-surface-400 flex-shrink-0 mt-0.5" />
          <p>
            Your account is secured with 256-bit JWT authentication and salted BCrypt hashing. Passwords are never serialized or transmitted in readable formats.
          </p>
        </div>
      </div>
    </div>
  );
};

export default StudentProfilePage;
