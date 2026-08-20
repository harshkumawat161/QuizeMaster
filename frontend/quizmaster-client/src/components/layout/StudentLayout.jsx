import React, { useState } from "react";
import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import {
  LayoutDashboard,
  Compass,
  History,
  TrendingUp,
  Trophy,
  User as UserIcon,
  LogOut,
  Menu,
  X,
} from "lucide-react";
import { useAuth } from "../../hooks/useAuth";
import { useToast } from "../../hooks/useToast";
import { cn } from "../../utils/helpers";

const studentNavItems = [
  { name: "Dashboard", href: "/student/dashboard", icon: LayoutDashboard },
  { name: "Explore Quizzes", href: "/student/quizzes", icon: Compass },
  { name: "My Attempts", href: "/student/attempts", icon: History },
  { name: "Performance", href: "/student/performance", icon: TrendingUp },
  { name: "Leaderboard", href: "/student/leaderboard", icon: Trophy },
  { name: "Profile", href: "/student/profile", icon: UserIcon },
];

const StudentLayout = () => {
  const { user, logout } = useAuth();
  const { info } = useToast();
  const navigate = useNavigate();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  const handleLogout = () => {
    logout();
    info("You have been signed out.");
    navigate("/login");
  };

  return (
    <div className="min-h-screen bg-surface-50 flex flex-col">
      {/* Top Navbar */}
      <header className="sticky top-0 z-40 bg-white/90 backdrop-blur-md border-b border-surface-200">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div className="flex items-center justify-between h-16">
            {/* Brand Logo */}
            <div className="flex items-center gap-8">
              <Link to="/student/dashboard" className="flex items-center gap-3 group">
                <div className="h-9 w-9 rounded-xl bg-brand-600 flex items-center justify-center text-white font-bold text-lg shadow-soft group-hover:scale-105 transition-transform">
                  Q
                </div>
                <span className="font-bold text-lg tracking-tight text-surface-900 font-sans">
                  QuizMaster
                </span>
              </Link>

              {/* Desktop Nav Links */}
              <nav className="hidden md:flex items-center gap-1.5">
                {studentNavItems.map((item) => {
                  const Icon = item.icon;
                  return (
                    <NavLink
                      key={item.name}
                      to={item.href}
                      className={({ isActive }) =>
                        cn(
                          "flex items-center gap-2 px-3.5 py-2 rounded-xl text-sm font-medium transition-all duration-200",
                          isActive
                            ? "bg-brand-50 text-brand-700 font-semibold"
                            : "text-surface-600 hover:text-surface-900 hover:bg-surface-100/70"
                        )
                      }
                    >
                      <Icon className="w-4 h-4" />
                      <span>{item.name}</span>
                    </NavLink>
                  );
                })}
              </nav>
            </div>

            {/* Desktop User Profile & Sign Out */}
            <div className="hidden md:flex items-center gap-4">
              <div className="flex items-center gap-2.5 px-3 py-1.5 rounded-xl bg-surface-100/60 border border-surface-200/60">
                <div className="h-7 w-7 rounded-lg bg-brand-600 flex items-center justify-center font-bold text-white text-xs">
                  {user?.name?.charAt(0)?.toUpperCase() || "S"}
                </div>
                <span className="text-xs font-semibold text-surface-800">
                  {user?.name || "Student"}
                </span>
              </div>
              <button
                onClick={handleLogout}
                className="p-2 rounded-xl text-surface-500 hover:text-rose-600 hover:bg-rose-50 transition-colors"
                title="Sign out"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>

            {/* Mobile Hamburger Toggle */}
            <div className="flex md:hidden items-center gap-2">
              <button
                onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                className="p-2 rounded-xl text-surface-600 hover:bg-surface-100 focus:outline-none"
              >
                {mobileMenuOpen ? <X className="w-6 h-6" /> : <Menu className="w-6 h-6" />}
              </button>
            </div>
          </div>
        </div>

        {/* Mobile Navigation Drawer */}
        {mobileMenuOpen && (
          <div className="md:hidden border-t border-surface-200 bg-white px-4 py-4 space-y-1.5 animate-fade-in shadow-xl">
            {studentNavItems.map((item) => {
              const Icon = item.icon;
              return (
                <NavLink
                  key={item.name}
                  to={item.href}
                  onClick={() => setMobileMenuOpen(false)}
                  className={({ isActive }) =>
                    cn(
                      "flex items-center gap-3 px-4 py-2.5 rounded-xl text-sm font-medium transition-colors",
                      isActive
                        ? "bg-brand-50 text-brand-700 font-semibold"
                        : "text-surface-600 hover:bg-surface-50 hover:text-surface-900"
                    )
                  }
                >
                  <Icon className="w-5 h-5" />
                  <span>{item.name}</span>
                </NavLink>
              );
            })}
            <div className="pt-3 border-t border-surface-100 flex items-center justify-between px-2">
              <div className="flex items-center gap-2">
                <div className="h-8 w-8 rounded-lg bg-brand-600 flex items-center justify-center font-bold text-white text-xs">
                  {user?.name?.charAt(0)?.toUpperCase() || "S"}
                </div>
                <div>
                  <p className="text-xs font-semibold text-surface-900">{user?.name}</p>
                  <p className="text-[11px] text-surface-500">{user?.email}</p>
                </div>
              </div>
              <button
                onClick={() => {
                  setMobileMenuOpen(false);
                  handleLogout();
                }}
                className="px-3 py-1.5 rounded-lg text-xs font-medium text-rose-600 hover:bg-rose-50 transition-colors"
              >
                Sign Out
              </button>
            </div>
          </div>
        )}
      </header>

      {/* Main Page Body */}
      <main className="flex-1 max-w-7xl w-full mx-auto p-4 sm:p-6 lg:p-8">
        <Outlet />
      </main>
    </div>
  );
};

export default StudentLayout;
