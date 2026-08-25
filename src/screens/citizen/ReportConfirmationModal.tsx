import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import {
  Check,
  CheckCircle2,
  CloudOff,
  Copy,
  ExternalLink,
  Eye,
  Home,
  ListOrdered,
  X
} from "lucide-react";

interface ReportConfirmationModalProps {
  reportId: string | null;
  isOpen: boolean;
  onClose: () => void;
  onViewReport: (reportId: string) => void;
  onViewOfflineReports: () => void;
  onBackToHome: () => void;
}

export const ReportConfirmationModal: React.FC<ReportConfirmationModalProps> = ({
  reportId,
  isOpen,
  onClose,
  onViewReport,
  onViewOfflineReports,
  onBackToHome
}) => {
  const { reports } = useCivicLoop();
  const [copied, setCopied] = useState(false);

  if (!isOpen || !reportId) return null;

  const report = reports.find((r) => r.id === reportId);
  const isOffline = (report as any)?.syncStatus === "PENDING" || (report as any)?.isOffline === true;

  const rawTimestamp = report?.timestamp || new Date().toISOString();
  const formattedDate = new Date(rawTimestamp).toLocaleString("en-US", {
    day: "numeric",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit"
  });

  const effectiveId = report?.id || reportId;

  const handleCopyId = () => {
    navigator.clipboard.writeText(effectiveId);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs overflow-y-auto animate-in fade-in duration-200">
      <div
        id="report-confirmation-dialog"
        className="relative w-full max-w-md bg-white rounded-3xl shadow-2xl border border-[#E2ECE6] overflow-hidden my-8 p-6 text-center"
      >
        {/* Close Icon */}
        <button
          onClick={onClose}
          className="absolute top-4 right-4 w-8 h-8 rounded-full bg-gray-100 hover:bg-gray-200 text-[#647067] flex items-center justify-center transition-colors cursor-pointer"
        >
          <X className="w-4 h-4" />
        </button>

        {isOffline ? (
          /* Offline / Saved Locally View */
          <>
            {/* Header Icon */}
            <div className="mx-auto w-16 h-16 rounded-full bg-[#FEF3C7] text-[#D97706] flex items-center justify-center mb-4">
              <div className="w-12 h-12 rounded-full bg-[#D97706] text-white flex items-center justify-center shadow-md">
                <CloudOff className="w-6 h-6" />
              </div>
            </div>

            <h3 className="text-xl font-bold text-[#17211B]">
              Report Saved Offline
            </h3>
            <p className="text-sm text-[#647067] mt-1.5 px-2">
              You're offline right now. Your report is saved on this device and will be submitted when you're back online.
            </p>

            {/* Details Card */}
            <div className="mt-6 p-4 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] text-left space-y-3">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-[11px] font-bold text-[#647067] uppercase">Local Queue Ref</p>
                  <p className="text-sm font-semibold font-mono text-[#17211B] mt-0.5">{effectiveId}</p>
                </div>
                <button
                  onClick={handleCopyId}
                  id="btn-copy-offline-ref"
                  className="p-2 rounded-lg bg-white border border-[#E2ECE6] hover:bg-gray-50 text-[#647067] transition-all cursor-pointer"
                  title="Copy local reference"
                >
                  {copied ? <Check className="w-4 h-4 text-[#166534]" /> : <Copy className="w-4 h-4" />}
                </button>
              </div>

              <div className="h-px bg-[#E2ECE6]" />

              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-[#647067]">Sync Status</span>
                <span className="px-2.5 py-0.5 rounded-full bg-[#FEF3C7] text-[#D97706] font-bold text-[11px]">
                  Pending Sync
                </span>
              </div>

              <div className="h-px bg-[#E2ECE6]" />

              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-[#647067]">Saved on</span>
                <span className="text-[#17211B] font-medium">{formattedDate}</span>
              </div>
            </div>

            {/* Actions */}
            <div className="mt-6 space-y-2.5">
              <button
                id="btn-view-offline-reports"
                onClick={onViewOfflineReports}
                className="w-full py-3 rounded-xl bg-[#D97706] hover:bg-[#B45309] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-md transition-all cursor-pointer"
              >
                <ListOrdered className="w-4 h-4" />
                View Offline Reports
              </button>

              <button
                id="btn-offline-back-to-home"
                onClick={onBackToHome}
                className="w-full py-3 rounded-xl border border-[#D8E5DD] hover:bg-gray-50 text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                <Home className="w-4 h-4 text-[#647067]" />
                Back to Home
              </button>
            </div>
          </>
        ) : (
          /* Online / Successfully Submitted View */
          <>
            {/* Success Checkmark Badge */}
            <div className="mx-auto w-16 h-16 rounded-full bg-[#DCFCE7] text-[#166534] flex items-center justify-center mb-4">
              <div className="w-12 h-12 rounded-full bg-[#166534] text-white flex items-center justify-center shadow-md">
                <Check className="w-6 h-6 stroke-[3]" />
              </div>
            </div>

            <h3 className="text-xl font-bold text-[#17211B]">
              Report Submitted
            </h3>
            <p className="text-sm text-[#647067] mt-1.5 px-2">
              Your waste report has been successfully submitted to municipal sanitation.
            </p>

            {/* Details Card */}
            <div className="mt-6 p-4 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] text-left space-y-3">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-[11px] font-bold text-[#647067] uppercase">Report ID</p>
                  <p className="text-sm font-semibold font-mono text-[#17211B] mt-0.5">{effectiveId}</p>
                </div>
                <button
                  onClick={handleCopyId}
                  id="btn-copy-report-id"
                  className="p-2 rounded-lg bg-white border border-[#E2ECE6] hover:bg-gray-50 text-[#647067] transition-all cursor-pointer flex items-center gap-1 text-xs"
                  title="Copy Report ID"
                >
                  {copied ? (
                    <>
                      <Check className="w-3.5 h-3.5 text-[#166534]" />
                      <span className="text-[#166534] font-bold text-[11px]">Copied</span>
                    </>
                  ) : (
                    <>
                      <Copy className="w-3.5 h-3.5" />
                      <span className="text-[11px]">Copy</span>
                    </>
                  )}
                </button>
              </div>

              <div className="h-px bg-[#E2ECE6]" />

              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-[#647067]">Status</span>
                <span className="px-2.5 py-0.5 rounded-full bg-[#DCFCE7] text-[#166534] font-bold text-[11px]">
                  Submitted
                </span>
              </div>

              <div className="h-px bg-[#E2ECE6]" />

              <div className="flex items-center justify-between text-xs">
                <span className="font-semibold text-[#647067]">Submitted on</span>
                <span className="text-[#17211B] font-medium">{formattedDate}</span>
              </div>
            </div>

            {/* Actions */}
            <div className="mt-6 space-y-2.5">
              <button
                id="btn-view-report-details"
                onClick={() => onViewReport(effectiveId)}
                className="w-full py-3 rounded-xl bg-[#166534] hover:bg-[#15803D] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-md transition-all cursor-pointer"
              >
                <Eye className="w-4 h-4" />
                View Report
              </button>

              <button
                id="btn-back-to-home"
                onClick={onBackToHome}
                className="w-full py-3 rounded-xl border border-[#D8E5DD] hover:bg-gray-50 text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-all cursor-pointer"
              >
                <Home className="w-4 h-4 text-[#647067]" />
                Back to Home
              </button>
            </div>
          </>
        )}
      </div>
    </div>
  );
};
