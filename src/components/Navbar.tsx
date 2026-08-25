import React from "react";
import { useCivicLoop } from "../context/CivicLoopContext";
import { Role } from "../types";
import { CivicLoopLogo } from "./CivicLoopLogo";
import {
  Coins,
  ShieldCheck,
  Truck,
  User,
  LogOut,
  MapPin,
  Sparkles,
  HelpCircle
} from "lucide-react";

interface NavbarProps {
  currentView: string;
  onNavigate: (view: string) => void;
  onOpenLogin: () => void;
  onReplaySplash?: () => void;
  onReplayOnboarding?: () => void;
  onSignOut?: () => void;
}

export const Navbar: React.FC<NavbarProps> = ({
  currentView,
  onNavigate,
  onOpenLogin,
  onReplaySplash,
  onReplayOnboarding,
  onSignOut
}) => {
  const { currentUser, switchRole } = useCivicLoop();

  return (
    <header className="sticky top-0 z-40 bg-[#1B4332] text-white shadow-md border-b border-[#2D6A4F]/40">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex items-center justify-between h-16">
          {/* Logo & Brand */}
          <div
            id="brand-logo"
            className="flex items-center gap-3 cursor-pointer group"
            onClick={() => {
              if (currentUser.role === Role.CITIZEN) onNavigate("dashboard");
              else if (currentUser.role === Role.WORKER) onNavigate("worker_dashboard");
              else onNavigate("admin_dashboard");
            }}
          >
            <div className="w-11 h-11 rounded-xl bg-white flex items-center justify-center border border-[#52B788]/30 shadow-md p-0.5 group-hover:scale-105 transition-transform">
              <CivicLoopLogo size={36} variant="emblem" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <div className="flex items-baseline tracking-tight font-bold text-lg">
                  <span className="text-white">Civic</span>
                  <span className="text-[#4ADE80]">Loop</span>
                </div>
                <span className="text-[10px] uppercase font-bold tracking-wider px-2 py-0.5 rounded-full bg-[#52B788]/20 text-[#B7E4C7] border border-[#52B788]/30">
                  Closed Loop OS
                </span>
              </div>
              <p className="text-xs text-[#B7E4C7] hidden sm:block">
                Cleaner cities. Smarter communities.
              </p>
            </div>
          </div>

          {/* Quick Role Switcher */}
          <div className="flex items-center gap-1.5 bg-[#143225] p-1 rounded-xl border border-[#2D6A4F]/60">
            <button
              id="role-btn-citizen"
              onClick={() => {
                switchRole(Role.CITIZEN);
                onNavigate("dashboard");
              }}
              className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                currentUser.role === Role.CITIZEN
                  ? "bg-[#2D6A4F] text-white shadow-sm"
                  : "text-[#B7E4C7] hover:text-white hover:bg-[#2D6A4F]/30"
              }`}
            >
              <User className="w-3.5 h-3.5" />
              <span className="hidden md:inline">Citizen</span>
            </button>

            <button
              id="role-btn-worker"
              onClick={() => {
                switchRole(Role.WORKER);
                onNavigate("worker_dashboard");
              }}
              className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                currentUser.role === Role.WORKER
                  ? "bg-[#2D6A4F] text-white shadow-sm"
                  : "text-[#B7E4C7] hover:text-white hover:bg-[#2D6A4F]/30"
              }`}
            >
              <Truck className="w-3.5 h-3.5" />
              <span className="hidden md:inline">Worker Fleet</span>
            </button>

            <button
              id="role-btn-admin"
              onClick={() => {
                switchRole(Role.ADMIN);
                onNavigate("admin_dashboard");
              }}
              className={`flex items-center gap-1.5 px-2.5 py-1.5 rounded-lg text-xs font-semibold transition-all ${
                currentUser.role === Role.ADMIN
                  ? "bg-[#2D6A4F] text-white shadow-sm"
                  : "text-[#B7E4C7] hover:text-white hover:bg-[#2D6A4F]/30"
              }`}
            >
              <ShieldCheck className="w-3.5 h-3.5" />
              <span className="hidden md:inline">Municipal Admin</span>
            </button>
          </div>

          {/* User Credits & Profile */}
          <div className="flex items-center gap-3">
            {currentUser.role === Role.CITIZEN && (
              <button
                id="wallet-quick-badge"
                onClick={() => onNavigate("wallet")}
                className="flex items-center gap-2 bg-[#2D6A4F]/60 hover:bg-[#2D6A4F] border border-[#52B788]/40 px-3 py-1.5 rounded-full transition-all cursor-pointer shadow-sm group"
                title="View Civic Wallet & Rewards"
              >
                <Coins className="w-4 h-4 text-[#FBBF24] group-hover:scale-110 transition-transform" />
                <span className="text-sm font-bold text-white tracking-wide">
                  {currentUser.credits}
                </span>
                <span className="text-[11px] text-[#B7E4C7] hidden sm:inline">pts</span>
              </button>
            )}

            <div className="flex items-center gap-2 pl-1">
              <div className="text-right hidden sm:block">
                <p className="text-xs font-bold text-white">{currentUser.name}</p>
                <p className="text-[10px] text-[#B7E4C7] flex items-center gap-1 justify-end">
                  <MapPin className="w-2.5 h-2.5" />
                  {currentUser.assignedWard || "Ward 04"}
                </p>
              </div>

              {onReplayOnboarding && (
                <button
                  id="btn-replay-onboarding"
                  onClick={onReplayOnboarding}
                  className="w-9 h-9 rounded-full bg-[#2D6A4F] border border-[#52B788]/40 flex items-center justify-center text-[#B7E4C7] hover:text-white hover:bg-[#52B788]/30 transition-colors shadow-sm"
                  title="Replay Onboarding Tour"
                >
                  <HelpCircle className="w-4 h-4" />
                </button>
              )}

              {onReplaySplash && (
                <button
                  id="btn-replay-splash"
                  onClick={onReplaySplash}
                  className="w-9 h-9 rounded-full bg-[#2D6A4F] border border-[#52B788]/40 flex items-center justify-center text-[#B7E4C7] hover:text-white hover:bg-[#52B788]/30 transition-colors shadow-sm"
                  title="Replay Splash Screen Animation"
                >
                  <Sparkles className="w-4 h-4" />
                </button>
              )}

              <button
                id="btn-auth-menu"
                onClick={onSignOut || onOpenLogin}
                className="w-9 h-9 rounded-full bg-[#2D6A4F] border border-[#52B788]/40 flex items-center justify-center text-white hover:bg-[#52B788] hover:text-[#1B4332] transition-colors shadow-sm"
                title="Sign Out / Switch Account"
              >
                <LogOut className="w-4 h-4" />
              </button>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};
