import React from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { SmartCityMap } from "../../components/SmartCityMap";
import { ReportStatus, CATEGORY_INFO } from "../../types";
import {
  Camera,
  Coins,
  Trophy,
  Navigation,
  CheckCircle,
  Clock,
  Sparkles,
  ArrowRight,
  TrendingUp,
  Award,
  ShieldCheck,
  FolderOpen
} from "lucide-react";

interface CitizenDashboardProps {
  onOpenReportModal: () => void;
  onNavigate: (view: string, id?: string) => void;
  onOpenVerification: (ticketId: string) => void;
}

export const CitizenDashboard: React.FC<CitizenDashboardProps> = ({
  onOpenReportModal,
  onNavigate,
  onOpenVerification
}) => {
  const { currentUser, reports, tickets, workers } = useCivicLoop();

  // Active tickets submitted by this citizen or relevant to this ward
  const activeReport = reports.find(
    (r) =>
      r.status !== ReportStatus.RESOLVED &&
      r.status !== ReportStatus.DISMISSED
  ) || reports[0];

  const activeTicket = activeReport
    ? tickets.find((t) => t.reportId === activeReport.id)
    : null;

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-300">
      {/* Top Welcome & Impact Banner */}
      <div className="bg-gradient-to-r from-[#1B4332] via-[#2D6A4F] to-[#1B4332] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/20 relative overflow-hidden">
        {/* Background decorative vectors */}
        <div className="absolute right-0 top-0 w-80 h-full opacity-10 pointer-events-none flex items-center justify-center">
          <Sparkles className="w-64 h-64 text-[#B7E4C7]" />
        </div>

        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <div className="flex items-center gap-2">
              <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC] border border-[#52B788]/40">
                Autonomous Municipal Loop
              </span>
              <span className="text-xs text-[#B7E4C7]">
                • {currentUser.assignedWard || "Ward 04"}
              </span>
            </div>

            <h1 className="text-2xl md:text-3xl font-extrabold tracking-tight">
              Hello, {currentUser.name}! 🌱
            </h1>

            <p className="text-[#D8F3DC] text-sm max-w-xl">
              Transform your neighborhood from waste dumping into verified clean streets.
              Every closed-loop report earns redeemable Civic Credits!
            </p>
          </div>

          {/* Citizen Stats Pill Card */}
          <div className="flex items-center gap-4 bg-[#143024]/80 backdrop-blur-md p-4 rounded-2xl border border-[#52B788]/30">
            <div className="text-center px-2">
              <p className="text-[11px] font-bold text-[#B7E4C7] uppercase tracking-wider">
                Available Credits
              </p>
              <div className="flex items-center justify-center gap-1.5 mt-0.5">
                <Coins className="w-5 h-5 text-[#FBBF24]" />
                <span className="text-2xl font-black text-white">{currentUser.credits}</span>
              </div>
              <p className="text-[10px] text-[#A7F3D0] mt-0.5">≈ ₹{currentUser.credits}.00 Value</p>
            </div>

            <div className="h-10 w-px bg-[#2D6A4F]" />

            <div className="text-center px-2">
              <p className="text-[11px] font-bold text-[#B7E4C7] uppercase tracking-wider">
                Impact Score
              </p>
              <div className="flex items-center justify-center gap-1.5 mt-0.5">
                <Trophy className="w-5 h-5 text-[#34D399]" />
                <span className="text-2xl font-black text-white">{currentUser.impactScore}</span>
              </div>
              <p className="text-[10px] text-[#A7F3D0] mt-0.5">Rank #3 in Ward 04</p>
            </div>
          </div>
        </div>
      </div>

      {/* Primary Action Buttons (Bento Quick Grid) */}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <button
          id="btn-quick-report"
          onClick={onOpenReportModal}
          className="group flex flex-col justify-between p-5 rounded-2xl bg-white border border-[#E2ECE6] hover:border-[#2D6A4F] hover:shadow-md transition-all text-left cursor-pointer"
        >
          <div className="w-12 h-12 rounded-xl bg-[#1B4332] text-white flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform">
            <Camera className="w-6 h-6 text-[#D8F3DC]" />
          </div>
          <div className="mt-4">
            <h3 className="font-bold text-sm text-[#1B4332] group-hover:text-[#2D6A4F]">
              Report Waste
            </h3>
            <p className="text-xs text-[#52796F] mt-0.5">
              Instant AI validation & auto-dispatch (+40 pts)
            </p>
          </div>
        </button>

        <button
          id="btn-quick-tracking"
          onClick={() => {
            if (activeTicket) onNavigate("tracking", activeTicket.id);
            else onNavigate("my_reports");
          }}
          className="group flex flex-col justify-between p-5 rounded-2xl bg-white border border-[#E2ECE6] hover:border-[#2D6A4F] hover:shadow-md transition-all text-left cursor-pointer"
        >
          <div className="w-12 h-12 rounded-xl bg-[#2D6A4F] text-white flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform">
            <Navigation className="w-6 h-6 text-[#D8F3DC]" />
          </div>
          <div className="mt-4">
            <h3 className="font-bold text-sm text-[#1B4332] group-hover:text-[#2D6A4F]">
              Live Closed-Loop Tracking
            </h3>
            <p className="text-xs text-[#52796F] mt-0.5">
              Watch real-time worker dispatch ETA
            </p>
          </div>
        </button>

        <button
          id="btn-quick-wallet"
          onClick={() => onNavigate("wallet")}
          className="group flex flex-col justify-between p-5 rounded-2xl bg-white border border-[#E2ECE6] hover:border-[#2D6A4F] hover:shadow-md transition-all text-left cursor-pointer"
        >
          <div className="w-12 h-12 rounded-xl bg-[#E8F5E9] text-[#1B4332] flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform border border-[#C8E6C9]">
            <Coins className="w-6 h-6 text-[#D97706]" />
          </div>
          <div className="mt-4">
            <h3 className="font-bold text-sm text-[#1B4332] group-hover:text-[#2D6A4F]">
              Rewards Marketplace
            </h3>
            <p className="text-xs text-[#52796F] mt-0.5">
              Redeem Metro passes, groceries & utility rebates
            </p>
          </div>
        </button>

        <button
          id="btn-quick-leaderboard"
          onClick={() => onNavigate("leaderboard")}
          className="group flex flex-col justify-between p-5 rounded-2xl bg-white border border-[#E2ECE6] hover:border-[#2D6A4F] hover:shadow-md transition-all text-left cursor-pointer"
        >
          <div className="w-12 h-12 rounded-xl bg-[#FEF3C7] text-[#92400E] flex items-center justify-center shadow-sm group-hover:scale-105 transition-transform border border-[#FDE68A]">
            <Award className="w-6 h-6 text-[#D97706]" />
          </div>
          <div className="mt-4">
            <h3 className="font-bold text-sm text-[#1B4332] group-hover:text-[#2D6A4F]">
              Ward Leaderboard
            </h3>
            <p className="text-xs text-[#52796F] mt-0.5">
              View top eco-citizens & resolution rankings
            </p>
          </div>
        </button>
      </div>

      {/* Active Closed-Loop Incident Tracker */}
      {activeReport && (
        <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2">
              <span className="w-2.5 h-2.5 rounded-full bg-[#2D6A4F] animate-ping" />
              <h2 className="text-base font-bold text-[#1B4332]">
                Active Closed-Loop Lifecycle
              </h2>
            </div>
            <span
              className="text-xs font-bold px-3 py-1 rounded-full text-[#1B4332] bg-[#E8F5E9] border border-[#C8E6C9]"
            >
              {activeReport.status.replace(/_/g, " ")}
            </span>
          </div>

          <div className="grid md:grid-cols-3 gap-4 items-center bg-[#F7FAF8] p-4 rounded-xl border border-[#E2ECE6]">
            <div className="md:col-span-2 space-y-2">
              <div className="flex items-center gap-2">
                <span
                  className="text-[11px] font-bold px-2 py-0.5 rounded uppercase"
                  style={{
                    backgroundColor: CATEGORY_INFO[activeReport.category]?.bg,
                    color: CATEGORY_INFO[activeReport.category]?.color
                  }}
                >
                  {CATEGORY_INFO[activeReport.category]?.name || activeReport.category}
                </span>
                <span className="text-xs text-[#52796F]">
                  📍 {activeReport.address} ({activeReport.ward})
                </span>
              </div>
              <p className="text-sm font-semibold text-[#1B4332]">
                "{activeReport.description}"
              </p>
              <div className="flex items-center gap-4 text-xs text-[#52796F]">
                <span>AI Trust Score: <strong className="text-[#2D6A4F]">{activeReport.aiTrustScore}%</strong></span>
                <span>Est. Volume: <strong>{activeReport.estimatedVolumeKg} kg</strong></span>
              </div>
            </div>

            <div className="flex flex-col gap-2">
              {activeReport.status === ReportStatus.CLEANED_PENDING_CONFIRMATION && activeTicket ? (
                <button
                  id="btn-review-verification"
                  onClick={() => onOpenVerification(activeTicket.id)}
                  className="w-full py-2.5 px-4 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white font-bold text-xs flex items-center justify-center gap-2 shadow-md transition-all cursor-pointer"
                >
                  <CheckCircle className="w-4 h-4 text-[#86EFAC]" />
                  Review Cleanup & Claim +30 Credits
                </button>
              ) : activeTicket ? (
                <button
                  id="btn-track-ticket"
                  onClick={() => onNavigate("tracking", activeTicket.id)}
                  className="w-full py-2.5 px-4 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white font-bold text-xs flex items-center justify-center gap-2 shadow-sm transition-all cursor-pointer"
                >
                  <Navigation className="w-4 h-4 text-[#D8F3DC]" />
                  Track Live Dispatch
                </button>
              ) : (
                <button
                  onClick={onOpenReportModal}
                  className="w-full py-2.5 px-4 rounded-xl bg-[#1B4332] text-white font-bold text-xs"
                >
                  Report Incident
                </button>
              )}
            </div>
          </div>

          {/* 4-Stage Lifecycle Stepper */}
          <div className="grid grid-cols-4 gap-2 pt-2">
            {[
              { label: "1. Reported", desc: "Citizen Geo-Pin", done: true },
              { label: "2. AI Validated", desc: "Category & Trust", done: true },
              {
                label: "3. Dispatched",
                desc: activeTicket?.workerName || "Fleet En Route",
                done:
                  activeReport.status !== ReportStatus.SUBMITTED
              },
              {
                label: "4. Verified",
                desc: "Citizen Confirmed",
                done: activeReport.status === ReportStatus.RESOLVED
              }
            ].map((step, idx) => (
              <div key={idx} className="text-center space-y-1">
                <div
                  className={`h-2 rounded-full transition-all ${
                    step.done ? "bg-[#2D6A4F]" : "bg-[#D8E5DD]"
                  }`}
                />
                <p className="text-[11px] font-bold text-[#1B4332]">{step.label}</p>
                <p className="text-[10px] text-[#52796F] line-clamp-1">{step.desc}</p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Smart City Radar Map */}
      <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <div>
            <h2 className="text-base font-bold text-[#1B4332]">
              Live Smart City Radar & Fleet Grid
            </h2>
            <p className="text-xs text-[#52796F]">
              Real-time sanitation fleet locations, verified cleanup sites and recurring waste nodes.
            </p>
          </div>
          <button
            onClick={() => onNavigate("my_reports")}
            className="text-xs font-bold text-[#2D6A4F] hover:text-[#1B4332] flex items-center gap-1 cursor-pointer"
          >
            All Reports <ArrowRight className="w-3.5 h-3.5" />
          </button>
        </div>

        <SmartCityMap
          reports={reports}
          tickets={tickets}
          workers={workers}
          activeTicket={activeTicket}
          height="280px"
          onSelectTicket={(t) => onNavigate("tracking", t.id)}
        />
      </div>

      {/* Community Impact & Waste Segregation Guide */}
      <div className="grid md:grid-cols-2 gap-6">
        {/* Recent Closed Loops */}
        <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
              <ShieldCheck className="w-4 h-4 text-[#2D6A4F]" />
              Recent Ward 04 Cleanups
            </h3>
            <span className="text-[11px] text-[#52796F]">100% Geo-Verified</span>
          </div>

          <div className="space-y-3">
            {reports.slice(0, 3).map((rep) => (
              <div
                key={rep.id}
                className="flex items-center justify-between p-3 rounded-xl bg-[#F7FAF8] border border-[#E2ECE6]"
              >
                <div className="flex items-center gap-3">
                  <img
                    src={rep.imageUrl}
                    alt="Waste Site"
                    className="w-11 h-11 rounded-lg object-cover border border-[#D8E5DD]"
                  />
                  <div>
                    <h4 className="text-xs font-bold text-[#1B4332] line-clamp-1">
                      {rep.address}
                    </h4>
                    <p className="text-[11px] text-[#52796F]">
                      {rep.citizenName} • {rep.category}
                    </p>
                  </div>
                </div>

                <span
                  className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                    rep.status === ReportStatus.RESOLVED
                      ? "bg-[#E8F5E9] text-[#2D6A4F]"
                      : "bg-[#FEF3C7] text-[#B45309]"
                  }`}
                >
                  {rep.status === ReportStatus.RESOLVED ? "CLEANED" : "ACTIVE"}
                </span>
              </div>
            ))}
          </div>
        </div>

        {/* Segregation Guide */}
        <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
          <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-[#F59E0B]" />
            AI Segregation Guide & Credit Multipliers
          </h3>

          <div className="grid grid-cols-2 gap-2.5">
            <div className="p-3 rounded-xl bg-[#D8F3DC]/40 border border-[#52B788]/30">
              <p className="text-xs font-bold text-[#1B4332]">🍃 Organic Waste</p>
              <p className="text-[11px] text-[#2D6A4F] mt-0.5">Vegetable peels, food & leaves</p>
              <span className="inline-block mt-2 text-[10px] font-bold text-[#1B4332] bg-white px-2 py-0.5 rounded-md">
                +35 Credits
              </span>
            </div>

            <div className="p-3 rounded-xl bg-[#B7E4C7]/40 border border-[#52B788]/30">
              <p className="text-xs font-bold text-[#1B4332]">♻️ Dry Recyclables</p>
              <p className="text-[11px] text-[#2D6A4F] mt-0.5">Plastics, cans, cardboard</p>
              <span className="inline-block mt-2 text-[10px] font-bold text-[#1B4332] bg-white px-2 py-0.5 rounded-md">
                +45 Credits
              </span>
            </div>

            <div className="p-3 rounded-xl bg-[#FEE2E2]/60 border border-red-200">
              <p className="text-xs font-bold text-red-900">⚠️ E-Waste / Hazard</p>
              <p className="text-[11px] text-red-700 mt-0.5">Batteries, electronics, paint</p>
              <span className="inline-block mt-2 text-[10px] font-bold text-red-900 bg-white px-2 py-0.5 rounded-md">
                +60 Credits (Priority)
              </span>
            </div>

            <div className="p-3 rounded-xl bg-[#FEF3C7]/60 border border-amber-200">
              <p className="text-xs font-bold text-amber-900">🧱 Debris / Rubble</p>
              <p className="text-[11px] text-amber-800 mt-0.5">Bricks, cement, demolition</p>
              <span className="inline-block mt-2 text-[10px] font-bold text-amber-900 bg-white px-2 py-0.5 rounded-md">
                +50 Credits
              </span>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
