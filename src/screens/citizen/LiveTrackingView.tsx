import React from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { SmartCityMap } from "../../components/SmartCityMap";
import { TicketStatus, CATEGORY_INFO } from "../../types";
import {
  ArrowLeft,
  Truck,
  Phone,
  Clock,
  MapPin,
  CheckCircle,
  ShieldCheck,
  Navigation,
  Sparkles,
  Calendar
} from "lucide-react";

interface LiveTrackingViewProps {
  ticketId: string;
  onBack: () => void;
  onOpenVerification: (ticketId: string) => void;
}

export const LiveTrackingView: React.FC<LiveTrackingViewProps> = ({
  ticketId,
  onBack,
  onOpenVerification
}) => {
  const { tickets, workers, reports } = useCivicLoop();

  const ticket = tickets.find((t) => t.id === ticketId) || tickets[0];
  const report = reports.find((r) => r.id === ticket?.reportId);
  const worker = workers.find((w) => w.id === ticket?.workerId) || workers[0];

  if (!ticket) {
    return (
      <div className="p-8 text-center space-y-4">
        <p className="text-sm text-gray-500">Ticket not found.</p>
        <button
          onClick={onBack}
          className="px-4 py-2 rounded-xl bg-[#1B4332] text-white text-xs font-bold"
        >
          Back to Dashboard
        </button>
      </div>
    );
  }

  const isCleanupDone =
    ticket.status === TicketStatus.COMPLETED || ticket.status === TicketStatus.VERIFIED;

  const steps = [
    {
      label: "Report Submitted",
      desc: "Geo-anchored with timestamp",
      done: true,
      time: "10 mins ago"
    },
    {
      label: "Autonomous AI Classified",
      desc: "Category & fraud trust check (96%)",
      done: true,
      time: "8 mins ago"
    },
    {
      label: "Specialist En Route",
      desc: `${ticket.workerName || "Fleet unit"} dispatched`,
      done:
        ticket.status === TicketStatus.EN_ROUTE ||
        ticket.status === TicketStatus.ARRIVED ||
        ticket.status === TicketStatus.IN_PROGRESS ||
        isCleanupDone,
      time: "5 mins ago"
    },
    {
      label: "Site Arrived & Cleaned",
      desc: "Photographic proof recorded",
      done: isCleanupDone,
      time: isCleanupDone ? "Just now" : "Pending"
    },
    {
      label: "Closed-Loop Citizen Verified",
      desc: "+30 Bonus Credits awarded",
      done: ticket.status === TicketStatus.VERIFIED,
      time: ticket.status === TicketStatus.VERIFIED ? "Confirmed" : "Awaiting your review"
    }
  ];

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Top Bar Header */}
      <div className="flex items-center justify-between">
        <button
          onClick={onBack}
          className="flex items-center gap-2 px-3.5 py-2 rounded-xl bg-white border border-[#E2ECE6] text-xs font-bold text-[#1B4332] hover:bg-[#F1F6F3] transition-colors cursor-pointer"
        >
          <ArrowLeft className="w-4 h-4" /> Back to Dashboard
        </button>

        <span className="text-xs font-bold px-3 py-1 rounded-full bg-[#E8F5E9] text-[#2D6A4F] border border-[#C8E6C9]">
          Ticket #{ticket.id} • Closed Loop Active
        </span>
      </div>

      {/* Main Status & Map Grid */}
      <div className="grid lg:grid-cols-3 gap-6">
        {/* Left 2 Cols: Map & Worker Card */}
        <div className="lg:col-span-2 space-y-6">
          {/* Live GIS Navigation Map */}
          <div className="bg-white rounded-3xl p-5 border border-[#E2ECE6] shadow-sm space-y-3">
            <div className="flex items-center justify-between">
              <div>
                <h2 className="text-sm font-bold text-[#1B4332]">
                  Live Fleet Radar & GPS Route
                </h2>
                <p className="text-xs text-[#52796F]">
                  Target Site: {ticket.address}
                </p>
              </div>
              <span className="flex items-center gap-1.5 text-xs font-bold text-[#2D6A4F] bg-[#E8F5E9] px-2.5 py-1 rounded-lg">
                <span className="w-2 h-2 rounded-full bg-[#2D6A4F] animate-ping" />
                Live Radar
              </span>
            </div>

            <SmartCityMap
              tickets={[ticket]}
              workers={[worker]}
              activeTicket={ticket}
              height="300px"
            />
          </div>

          {/* Assigned Worker Specialist Card */}
          <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <span className="text-xs font-bold text-[#52796F] uppercase tracking-wider">
                Assigned Fleet Specialist
              </span>
              <span className="text-xs font-bold px-2.5 py-1 rounded-full bg-[#FEF3C7] text-[#92400E]">
                {ticket.status.replace(/_/g, " ")}
              </span>
            </div>

            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 p-4 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6]">
              <div className="flex items-center gap-3.5">
                <div className="w-12 h-12 rounded-2xl bg-[#1B4332] text-white flex items-center justify-center font-bold text-lg shadow-sm">
                  {worker.name.charAt(0)}
                </div>
                <div>
                  <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-1.5">
                    {worker.name}
                    <ShieldCheck className="w-4 h-4 text-[#2D6A4F]" />
                  </h3>
                  <p className="text-xs text-[#52796F]">
                    Sanitation Specialist • {worker.ward} • {worker.completedTasks} Cleanups Done
                  </p>
                </div>
              </div>

              <div className="flex items-center gap-3">
                <a
                  href={`tel:${worker.phone}`}
                  className="px-3.5 py-2 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white font-bold text-xs flex items-center gap-1.5 shadow-sm transition-all"
                >
                  <Phone className="w-3.5 h-3.5" /> Call Worker
                </a>
              </div>
            </div>

            {/* Response Metrics */}
            <div className="grid grid-cols-3 gap-3 text-center">
              <div className="p-3 rounded-xl bg-[#F7FAF8] border border-[#E2ECE6]">
                <p className="text-[10px] text-[#52796F] font-bold">ESTIMATED ARRIVAL</p>
                <p className="text-xs font-bold text-[#1B4332] mt-0.5">
                  {ticket.estimatedTimeMins || 15} Mins
                </p>
              </div>

              <div className="p-3 rounded-xl bg-[#F7FAF8] border border-[#E2ECE6]">
                <p className="text-[10px] text-[#52796F] font-bold">DISTANCE</p>
                <p className="text-xs font-bold text-[#2D6A4F] mt-0.5">
                  {ticket.distanceKm} km away
                </p>
              </div>

              <div className="p-3 rounded-xl bg-[#F7FAF8] border border-[#E2ECE6]">
                <p className="text-[10px] text-[#52796F] font-bold">AVG RESPONSE</p>
                <p className="text-xs font-bold text-[#D97706] mt-0.5">
                  {worker.avgResponseTimeMinutes} Mins SLA
                </p>
              </div>
            </div>
          </div>
        </div>

        {/* Right Col: Lifecycle Stepper & Action Card */}
        <div className="space-y-6">
          {/* Verification CTA if Completed */}
          {ticket.status === TicketStatus.COMPLETED && (
            <div className="bg-gradient-to-br from-[#1B4332] to-[#2D6A4F] text-white rounded-3xl p-6 shadow-lg border border-[#52B788]/30 space-y-3">
              <div className="flex items-center gap-2">
                <Sparkles className="w-5 h-5 text-[#FBBF24]" />
                <h3 className="font-bold text-sm">Site Cleaned & Ready!</h3>
              </div>
              <p className="text-xs text-[#D8F3DC]">
                Worker submitted post-cleanup photographic evidence. Review to confirm resolution and claim your +30 Civic Credits.
              </p>
              <button
                onClick={() => onOpenVerification(ticket.id)}
                className="w-full py-3 rounded-xl bg-[#52B788] hover:bg-[#40916C] text-[#1B4332] font-black text-xs flex items-center justify-center gap-2 shadow-md transition-all cursor-pointer"
              >
                <CheckCircle className="w-4 h-4" /> Review Cleanup & Claim +30 Pts
              </button>
            </div>
          )}

          {/* Evidence Preview */}
          <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
            <h3 className="text-xs font-bold text-[#1B4332] uppercase tracking-wider">
              Waste Evidence Snapshot
            </h3>

            <div className="relative rounded-2xl overflow-hidden border border-[#D8E5DD] aspect-video">
              <img
                src={ticket.beforeImageUrl}
                alt="Reported Waste Site"
                className="w-full h-full object-cover"
              />
              <span className="absolute top-2 left-2 bg-black/60 backdrop-blur-xs text-[10px] font-bold text-white px-2 py-0.5 rounded-md">
                ORIGINAL REPORT
              </span>
            </div>

            <div className="space-y-1.5 text-xs text-[#52796F]">
              <p><strong>Category:</strong> {CATEGORY_INFO[ticket.category]?.name || ticket.category}</p>
              <p><strong>Location:</strong> {ticket.address} ({ticket.ward})</p>
              <p><strong>Reported:</strong> {new Date(ticket.createdAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</p>
            </div>
          </div>

          {/* Detailed Stepper Timeline */}
          <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
            <h3 className="text-xs font-bold text-[#1B4332] uppercase tracking-wider">
              Closed-Loop Lifecycle Log
            </h3>

            <div className="space-y-4 relative before:absolute before:left-3.5 before:top-2 before:bottom-2 before:w-0.5 before:bg-[#E2ECE6]">
              {steps.map((step, idx) => (
                <div key={idx} className="relative flex items-start gap-3.5 z-10">
                  <div
                    className={`w-7 h-7 rounded-full flex items-center justify-center text-xs font-bold flex-shrink-0 ${
                      step.done
                        ? "bg-[#2D6A4F] text-white shadow-xs"
                        : "bg-[#F1F6F3] text-[#52796F] border border-[#D8E5DD]"
                    }`}
                  >
                    {step.done ? "✓" : idx + 1}
                  </div>

                  <div className="flex-1">
                    <div className="flex items-center justify-between">
                      <h4 className={`text-xs font-bold ${step.done ? "text-[#1B4332]" : "text-gray-400"}`}>
                        {step.label}
                      </h4>
                      <span className="text-[10px] text-[#52796F]">{step.time}</span>
                    </div>
                    <p className="text-[11px] text-[#52796F] mt-0.5">{step.desc}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
};
