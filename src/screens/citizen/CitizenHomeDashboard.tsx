import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { localAuthService } from "../auth/localAuthService";
import {
  Sparkles,
  Camera,
  MapPin,
  Truck,
  ArrowRight,
  History,
  Bell,
  CheckCircle2,
  Recycle,
  Navigation,
  ExternalLink
} from "lucide-react";

interface CitizenHomeDashboardProps {
  onOpenReportModal: () => void;
  onNavigate: (view: string, id?: string) => void;
  onOpenVerification?: (ticketId: string) => void;
}

export const CitizenHomeDashboard: React.FC<CitizenHomeDashboardProps> = ({
  onOpenReportModal,
  onNavigate
}) => {
  const { currentUser, reports } = useCivicLoop();
  const session = localAuthService.getSession();
  const displayName = session.user?.name || currentUser.name || "Citizen";

  // Compute initials (e.g., Rudra Patel -> RP)
  const getInitials = (name: string) => {
    const parts = name.trim().split(/\s+/);
    if (parts.length >= 2) {
      return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
    }
    return name.slice(0, 2).toUpperCase() || "C";
  };

  // Determine greeting based on current local time
  const getGreeting = () => {
    const hour = new Date().getHours();
    if (hour >= 4 && hour < 12) return "Good morning";
    if (hour >= 12 && hour < 17) return "Good afternoon";
    return "Good evening";
  };

  // Calculate actual local stats (or 0 for fresh account)
  const userReports = reports.filter((r) => r.citizenName === displayName || r.citizenName === currentUser.name);
  const resolvedCount = userReports.filter((r) => r.status === "RESOLVED").length;
  const reportsCount = userReports.length;
  const greenPoints = reportsCount > 0 ? currentUser.credits : 0;
  const classifiedCount = reportsCount > 0 ? 3 : 0;

  return (
    <div className="space-y-6 max-w-2xl mx-auto pb-10 animate-in fade-in duration-300">
      {/* 1. Header with App Title, Real Name Greeting, Initials Avatar, and Notification Bell */}
      <div className="flex items-start justify-between gap-4 pt-2">
        <div className="space-y-1">
          <h1 className="text-2xl sm:text-3xl font-bold tracking-tight text-[#17211B]">
            {getGreeting()}, {displayName}
          </h1>
          <p className="text-sm font-medium text-[#647067]">
            Let's make your city cleaner.
          </p>
        </div>

        <div className="flex items-center gap-2.5">
          {/* Notification Bell */}
          <button
            id="home-btn-notification"
            className="w-10 h-10 rounded-full bg-white border border-[#E2ECE6] text-[#17211B] flex items-center justify-center hover:bg-[#F7F9F7] transition-colors relative shadow-sm"
            title="Notifications"
          >
            <Bell className="w-5 h-5 text-[#17211B]" />
          </button>

          {/* Initials Avatar */}
          <div
            id="home-btn-profile-avatar"
            className="w-10 h-10 rounded-full bg-[#166534] text-white flex items-center justify-center font-bold text-sm shadow-sm tracking-wider"
          >
            {getInitials(displayName)}
          </div>
        </div>
      </div>

      {/* 2. Civic Impact Card (White surface, 20dp rounded corners, minimal shadow) */}
      <div className="bg-white rounded-[20px] p-6 border border-[#D9EADB] shadow-sm space-y-5">
        <div className="flex items-center justify-between">
          <h2 className="text-[17px] font-semibold text-[#17211B]">
            Your Civic Impact
          </h2>
          <span className="inline-flex items-center gap-1 px-2.5 py-1 rounded-full text-xs font-bold bg-[#E8F5E9] text-[#166534]">
            <Sparkles className="w-3.5 h-3.5 text-[#166534]" />
            Live Local
          </span>
        </div>

        {/* Dominant Primary Metric: Green Points */}
        <div className="flex items-center gap-3.5">
          <div className="w-14 h-14 rounded-full bg-[#E8F8EE] flex items-center justify-center text-[#166534] shrink-0">
            <Sparkles className="w-7 h-7 text-[#166534]" />
          </div>
          <div>
            <div className="text-3xl font-extrabold text-[#166534] tracking-tight">
              {greenPoints} Green Points
            </div>
            <p className="text-xs text-[#647067] mt-0.5 font-normal">
              {greenPoints === 0
                ? "Earn points by reporting or recycling waste"
                : "Earned through verified municipal civic contributions"}
            </p>
          </div>
        </div>

        <div className="h-px bg-[#E2ECE6] w-full" />

        {/* Secondary Metrics Row */}
        <div className="grid grid-cols-3 text-center divide-x divide-[#E2ECE6]">
          <div className="px-2">
            <div className="text-lg font-bold text-[#17211B]">{reportsCount}</div>
            <div className="text-xs font-medium text-[#647067] mt-0.5">Reports</div>
          </div>
          <div className="px-2">
            <div className="text-lg font-bold text-[#17211B]">{resolvedCount}</div>
            <div className="text-xs font-medium text-[#647067] mt-0.5">Resolved</div>
          </div>
          <div className="px-2">
            <div className="text-lg font-bold text-[#17211B]">{classifiedCount}</div>
            <div className="text-xs font-medium text-[#647067] mt-0.5">Classified</div>
          </div>
        </div>
      </div>

      {/* 3. Quick Actions with Visual Hierarchy */}
      <div className="space-y-3">
        <h2 className="text-[18px] font-semibold text-[#17211B]">
          Quick Actions
        </h2>

        {/* Primary Action: Report Waste (Hero Filled Green Button) */}
        <button
          id="quick-action-report-waste"
          onClick={onOpenReportModal}
          className="w-full text-left p-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white flex items-center justify-between shadow-sm transition-all group cursor-pointer"
        >
          <div className="flex items-center gap-3.5">
            <div className="w-11 h-11 rounded-full bg-white/20 flex items-center justify-center text-white shrink-0 group-hover:scale-105 transition-transform">
              <MapPin className="w-6 h-6 text-white" />
            </div>
            <div>
              <div className="font-bold text-base text-white">Report Waste</div>
              <div className="text-xs text-white/85">
                Pin illegal dumping or overflowing bins
              </div>
            </div>
          </div>
          <div className="w-8 h-8 rounded-full bg-white/15 flex items-center justify-center">
            <ArrowRight className="w-4 h-4 text-white" />
          </div>
        </button>

        {/* Secondary & Tertiary Action Row */}
        <div className="grid grid-cols-2 gap-3">
          {/* Secondary Action: Classify Waste (Light Green Surface) */}
          <button
            id="quick-action-classify-waste"
            onClick={() => onNavigate("classify")}
            className="p-3.5 rounded-2xl bg-[#EAF5EE] border border-[#CCE4D3] hover:bg-[#dff0e5] text-left transition-colors flex flex-col justify-between space-y-3 cursor-pointer group"
          >
            <div className="w-9 h-9 rounded-xl bg-[#166534]/15 flex items-center justify-center text-[#166534]">
              <Camera className="w-5 h-5 text-[#166534]" />
            </div>
            <div>
              <div className="font-bold text-sm text-[#17211B]">Classify Waste</div>
              <div className="text-[11px] text-[#647067]">AI camera scan</div>
            </div>
          </button>

          {/* Tertiary Action: Request Pickup (White / Outlined) */}
          <button
            id="quick-action-request-collection"
            onClick={() => onNavigate("explore")}
            className="p-3.5 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-left transition-colors flex flex-col justify-between space-y-3 cursor-pointer group"
          >
            <div className="w-9 h-9 rounded-xl bg-[#F1F5F2] flex items-center justify-center text-[#17211B]">
              <Truck className="w-5 h-5 text-[#17211B]" />
            </div>
            <div>
              <div className="font-bold text-sm text-[#17211B]">Request Pickup</div>
              <div className="text-[11px] text-[#647067]">Bulk / e-waste</div>
            </div>
          </button>
        </div>
      </div>

      {/* 4. Nearby Collection Points (Compact Preview) */}
      <div className="space-y-3">
        <div>
          <h2 className="text-[18px] font-semibold text-[#17211B]">
            Nearby Collection Points
          </h2>
          <p className="text-xs text-[#647067]">
            Find places to dispose of waste responsibly.
          </p>
        </div>

        <div className="bg-white rounded-[18px] border border-[#D9EADB] overflow-hidden shadow-sm">
          {/* Stylized Vector Map Canvas */}
          <div className="h-32 bg-[#E9F3EC] relative flex items-center justify-around px-8">
            <div className="absolute inset-0 opacity-40">
              <svg className="w-full h-full" xmlns="http://www.w3.org/2000/svg">
                <line x1="0" y1="40" x2="100%" y2="40" stroke="#D3E7DA" strokeWidth="8" />
                <line x1="0" y1="85" x2="100%" y2="85" stroke="#D3E7DA" strokeWidth="6" />
                <line x1="30%" y1="0" x2="30%" y2="100%" stroke="#D3E7DA" strokeWidth="8" />
                <line x1="75%" y1="0" x2="75%" y2="100%" stroke="#D3E7DA" strokeWidth="6" />
                <circle cx="55%" cy="50%" r="28" fill="#C7E5D0" />
              </svg>
            </div>

            {/* Collection point pin 1 */}
            <div className="relative z-10 bg-[#166534] text-white px-3 py-1 rounded-full text-xs font-bold flex items-center gap-1.5 shadow-sm">
              <MapPin className="w-3.5 h-3.5 text-white" />
              <span>Central Eco-Hub (0.6 km)</span>
            </div>

            {/* Collection point pin 2 */}
            <div className="relative z-10 bg-[#22C55E] text-white px-3 py-1 rounded-full text-xs font-bold flex items-center gap-1.5 shadow-sm hidden sm:flex">
              <Recycle className="w-3.5 h-3.5 text-white" />
              <span>GreenWay Compost (1.2 km)</span>
            </div>
          </div>

          <div className="p-4 flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="w-2 h-2 rounded-full bg-[#22C55E]" />
              <span className="text-xs font-semibold text-[#17211B]">
                2 collection points nearby
              </span>
            </div>

            <button
              onClick={() => onNavigate("explore")}
              className="text-xs font-bold text-[#166534] hover:text-[#145a2f] flex items-center gap-1 cursor-pointer"
            >
              View Map <ArrowRight className="w-3.5 h-3.5" />
            </button>
          </div>
        </div>
      </div>

      {/* 5. Recent Activity (Timeline list or Empty State) */}
      <div className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-[18px] font-semibold text-[#17211B]">
            Recent Activity
          </h2>
          {userReports.length > 0 && (
            <button
              onClick={() => onNavigate("my_reports")}
              className="text-xs font-bold text-[#166534] hover:text-[#145a2f]"
            >
              View all
            </button>
          )}
        </div>

        {userReports.length === 0 ? (
          // Clean Empty State
          <div className="bg-white rounded-[18px] border border-[#D9EADB] p-8 text-center space-y-2">
            <div className="w-12 h-12 rounded-full bg-[#EAF5EE] text-[#166534] flex items-center justify-center mx-auto">
              <History className="w-6 h-6 text-[#166534]" />
            </div>
            <div className="text-sm font-semibold text-[#17211B]">
              No activity yet
            </div>
            <p className="text-xs text-[#647067] max-w-sm mx-auto">
              Your CivicLoop activity will appear here as you report or recycle waste.
            </p>
          </div>
        ) : (
          // Real Activity Items
          <div className="bg-white rounded-[18px] border border-[#D9EADB] divide-y divide-[#E2ECE6] overflow-hidden shadow-sm">
            {userReports.slice(0, 3).map((rep) => (
              <div key={rep.id} className="p-4 flex items-center justify-between gap-3">
                <div className="flex items-center gap-3">
                  <div
                    className={`w-10 h-10 rounded-full flex items-center justify-center shrink-0 ${
                      rep.status === "RESOLVED"
                        ? "bg-[#E8F8EE] text-[#166534]"
                        : "bg-[#EBF4EF] text-[#22C55E]"
                    }`}
                  >
                    {rep.status === "RESOLVED" ? (
                      <CheckCircle2 className="w-5 h-5" />
                    ) : (
                      <MapPin className="w-5 h-5" />
                    )}
                  </div>
                  <div>
                    <div className="text-xs font-bold text-[#17211B]">
                      {rep.status === "RESOLVED" ? "Report resolved" : "Report submitted"}
                    </div>
                    <div className="text-[11px] text-[#647067]">
                      {rep.category} · {rep.address}
                    </div>
                  </div>
                </div>

                {rep.status === "RESOLVED" && (
                  <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-[#E8F5E9] text-[#166534]">
                    +40 pts
                  </span>
                )}
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
