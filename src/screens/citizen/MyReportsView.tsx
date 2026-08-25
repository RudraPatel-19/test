import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { ReportStatus, CATEGORY_INFO } from "../../types";
import {
  FolderOpen,
  Camera,
  Navigation,
  CheckCircle,
  Clock,
  MapPin,
  Sparkles,
  ArrowRight
} from "lucide-react";

interface MyReportsViewProps {
  onOpenReportModal: () => void;
  onNavigateTracking: (ticketId: string) => void;
  onOpenVerification: (ticketId: string) => void;
}

export const MyReportsView: React.FC<MyReportsViewProps> = ({
  onOpenReportModal,
  onNavigateTracking,
  onOpenVerification
}) => {
  const { reports, tickets } = useCivicLoop();
  const [filter, setFilter] = useState<"ALL" | "ACTIVE" | "RESOLVED">("ALL");

  const filteredReports = reports.filter((r) => {
    if (filter === "ACTIVE") return r.status !== ReportStatus.RESOLVED;
    if (filter === "RESOLVED") return r.status === ReportStatus.RESOLVED;
    return true;
  });

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-xl md:text-2xl font-extrabold text-[#1B4332]">
            My Waste Reports & Closed Loops
          </h1>
          <p className="text-xs text-[#52796F]">
            Track status from initial geo-tagging to verified municipal cleanup.
          </p>
        </div>

        <button
          onClick={onOpenReportModal}
          className="px-4 py-2.5 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white text-xs font-bold flex items-center gap-2 shadow-sm transition-all cursor-pointer w-fit"
        >
          <Camera className="w-4 h-4 text-[#86EFAC]" /> Report New Incident (+40 pts)
        </button>
      </div>

      {/* Filter Tabs */}
      <div className="flex gap-2 border-b border-[#E2ECE6] pb-3">
        {[
          { id: "ALL", label: `All Reports (${reports.length})` },
          {
            id: "ACTIVE",
            label: `In Progress (${reports.filter((r) => r.status !== ReportStatus.RESOLVED).length})`
          },
          {
            id: "RESOLVED",
            label: `Resolved (${reports.filter((r) => r.status === ReportStatus.RESOLVED).length})`
          }
        ].map((tab) => (
          <button
            key={tab.id}
            onClick={() => setFilter(tab.id as any)}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition-all cursor-pointer ${
              filter === tab.id
                ? "bg-[#1B4332] text-white shadow-xs"
                : "bg-white text-[#52796F] hover:bg-[#F1F6F3] border border-[#E2ECE6]"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Reports List */}
      <div className="space-y-4">
        {filteredReports.length === 0 ? (
          <div className="bg-white rounded-2xl p-12 text-center border border-[#E2ECE6] space-y-3">
            <FolderOpen className="w-10 h-10 text-[#2D6A4F] mx-auto opacity-50" />
            <h3 className="font-bold text-sm text-[#1B4332]">No reports in this category</h3>
            <p className="text-xs text-[#52796F]">
              Ready to clean up the neighborhood? Snap your first waste report!
            </p>
            <button
              onClick={onOpenReportModal}
              className="mt-2 px-4 py-2 rounded-xl bg-[#1B4332] text-white text-xs font-bold cursor-pointer"
            >
              Report Waste
            </button>
          </div>
        ) : (
          filteredReports.map((report) => {
            const correspondingTicket = tickets.find((t) => t.reportId === report.id);
            const isCleanedPending =
              report.status === ReportStatus.CLEANED_PENDING_CONFIRMATION;
            const isResolved = report.status === ReportStatus.RESOLVED;

            return (
              <div
                key={report.id}
                className="bg-white rounded-2xl p-5 border border-[#E2ECE6] shadow-xs hover:border-[#2D6A4F] transition-all flex flex-col md:flex-row md:items-center justify-between gap-5"
              >
                <div className="flex items-start gap-4">
                  <img
                    src={report.imageUrl}
                    alt={report.address}
                    className="w-20 h-20 rounded-xl object-cover border border-[#D8E5DD] flex-shrink-0"
                  />

                  <div className="space-y-1.5">
                    <div className="flex flex-wrap items-center gap-2">
                      <span
                        className="text-[10px] font-bold px-2 py-0.5 rounded uppercase"
                        style={{
                          backgroundColor: CATEGORY_INFO[report.category]?.bg,
                          color: CATEGORY_INFO[report.category]?.color
                        }}
                      >
                        {CATEGORY_INFO[report.category]?.name || report.category}
                      </span>

                      <span
                        className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                          isResolved
                            ? "bg-[#E8F5E9] text-[#2D6A4F]"
                            : isCleanedPending
                            ? "bg-[#FEF3C7] text-[#92400E] animate-pulse"
                            : "bg-[#F1F6F3] text-[#1B4332]"
                        }`}
                      >
                        {report.status.replace(/_/g, " ")}
                      </span>
                    </div>

                    <h3 className="font-bold text-sm text-[#1B4332] line-clamp-1">
                      {report.address}
                    </h3>
                    <p className="text-xs text-[#52796F] line-clamp-1">
                      "{report.description}"
                    </p>

                    <div className="flex items-center gap-3 text-[11px] text-[#52796F] pt-0.5">
                      <span>Ward: <strong>{report.ward}</strong></span>
                      <span>AI Trust: <strong className="text-[#2D6A4F]">{report.aiTrustScore}%</strong></span>
                      <span>{new Date(report.timestamp).toLocaleDateString()}</span>
                    </div>
                  </div>
                </div>

                {/* Actions */}
                <div className="flex items-center gap-3 flex-shrink-0">
                  {isCleanedPending && correspondingTicket ? (
                    <button
                      onClick={() => onOpenVerification(correspondingTicket.id)}
                      className="w-full md:w-auto px-4 py-2.5 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-all cursor-pointer"
                    >
                      <CheckCircle className="w-4 h-4 text-[#86EFAC]" />
                      Review & Confirm (+30 pts)
                    </button>
                  ) : correspondingTicket ? (
                    <button
                      onClick={() => onNavigateTracking(correspondingTicket.id)}
                      className="w-full md:w-auto px-4 py-2.5 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white font-bold text-xs flex items-center justify-center gap-1.5 shadow-sm transition-all cursor-pointer"
                    >
                      <Navigation className="w-4 h-4 text-[#D8F3DC]" />
                      Track Live Dispatch
                    </button>
                  ) : (
                    <span className="text-xs text-[#52796F] font-semibold">
                      Queued for Assignment
                    </span>
                  )}
                </div>
              </div>
            );
          })
        )}
      </div>
    </div>
  );
};
