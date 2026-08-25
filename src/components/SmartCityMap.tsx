import React, { useState } from "react";
import { Report, Ticket, SanitationWorker, TicketStatus, ReportStatus, Priority } from "../types";
import {
  MapPin,
  Truck,
  AlertTriangle,
  CheckCircle,
  X,
  Layers,
  Flame,
  Radio
} from "lucide-react";

interface SmartCityMapProps {
  reports?: Report[];
  tickets?: Ticket[];
  workers?: SanitationWorker[];
  activeTicket?: Ticket | null;
  height?: string;
  showLayerFilters?: boolean;
  onSelectTicket?: (ticket: Ticket) => void;
  onSelectReport?: (report: Report) => void;
}

export const SmartCityMap: React.FC<SmartCityMapProps> = ({
  reports = [],
  tickets = [],
  workers = [],
  activeTicket = null,
  height = "320px",
  showLayerFilters = true,
  onSelectTicket,
  onSelectReport
}) => {
  const [selectedFilter, setSelectedFilter] = useState<string>("ALL");
  const [selectedInspector, setSelectedInspector] = useState<{
    title: string;
    description: string;
    status: string;
    type: "ticket" | "report" | "worker" | "hotspot";
  } | null>(null);

  // Filtered elements
  const displayedTickets = tickets.filter((t) => {
    if (selectedFilter === "ACTIVE") return t.status !== TicketStatus.COMPLETED && t.status !== TicketStatus.VERIFIED;
    if (selectedFilter === "CLEANED") return t.status === TicketStatus.COMPLETED || t.status === TicketStatus.VERIFIED;
    return true;
  });

  // Base map coordinate bounding box for Metro City / Ward 04
  const mapCenterLat = 12.973;
  const mapCenterLng = 77.605;
  const latSpan = 0.035;
  const lngSpan = 0.055;

  const latToY = (lat: number) => {
    const y = ((mapCenterLat + latSpan / 2 - lat) / latSpan) * 100;
    return Math.max(10, Math.min(90, y));
  };

  const lngToX = (lng: number) => {
    const x = ((lng - (mapCenterLng - lngSpan / 2)) / lngSpan) * 100;
    return Math.max(8, Math.min(92, x));
  };

  return (
    <div
      id="smart-city-gis-map"
      className="relative w-full rounded-2xl overflow-hidden bg-[#16261E] border border-[#2D6A4F]/60 shadow-md select-none"
      style={{ height }}
    >
      {/* Visual Vector Grid & Roads Canvas */}
      <svg className="absolute inset-0 w-full h-full opacity-35" xmlns="http://www.w3.org/2000/svg">
        <defs>
          <pattern id="grid-pattern" width="40" height="40" patternUnits="userSpaceOnUse">
            <path d="M 40 0 L 0 0 0 40" fill="none" stroke="#2D6A4F" strokeWidth="0.75" />
          </pattern>
        </defs>
        <rect width="100%" height="100%" fill="url(#grid-pattern)" />
        {/* City Arterial Roads */}
        <path d="M 0 50 Q 200 70 400 45 T 800 60 T 1200 40" fill="none" stroke="#52B788" strokeWidth="2.5" strokeOpacity="0.4" />
        <path d="M 100 0 Q 150 150 120 300 T 180 500" fill="none" stroke="#52B788" strokeWidth="2" strokeOpacity="0.3" />
        <path d="M 450 0 L 480 500" fill="none" stroke="#52B788" strokeWidth="2.5" strokeOpacity="0.4" />
        <path d="M 0 220 L 1200 240" fill="none" stroke="#52B788" strokeWidth="2" strokeOpacity="0.3" />
        <path d="M 700 0 Q 680 180 750 400" fill="none" stroke="#52B788" strokeWidth="1.8" strokeOpacity="0.3" />
        {/* Ward Boundary Outline */}
        <polygon points="120,40 540,30 680,260 380,320 80,220" fill="#2D6A4F" fillOpacity="0.08" stroke="#52B788" strokeWidth="1.2" strokeDasharray="4 3" />
      </svg>

      {/* Top Status Header */}
      <div className="absolute top-3 left-3 right-3 flex items-center justify-between z-20 pointer-events-none">
        <div className="flex items-center gap-2 bg-[#1B4332]/90 backdrop-blur-md px-3 py-1.5 rounded-full border border-[#52B788]/40 shadow-sm pointer-events-auto">
          <span className="w-2.5 h-2.5 rounded-full bg-[#52B788] animate-pulse" />
          <span className="text-xs font-bold text-[#D8F3DC] tracking-wider uppercase">
            Live Smart City Grid • Ward 04
          </span>
        </div>

        <div className="bg-[#1F2937]/90 backdrop-blur-md px-2.5 py-1 rounded-md text-[11px] font-mono text-[#9CA3AF] border border-gray-700 pointer-events-auto">
          GPS 12.97°N, 77.59°E
        </div>
      </div>

      {/* Layer Filter Pills */}
      {showLayerFilters && (
        <div className="absolute top-13 left-3 z-20 flex flex-wrap gap-1.5">
          {["ALL", "ACTIVE", "CLEANED", "HOTSPOTS"].map((filter) => {
            const isSelected = selectedFilter === filter;
            return (
              <button
                key={filter}
                onClick={() => {
                  setSelectedFilter(filter);
                  if (filter === "HOTSPOTS") {
                    setSelectedInspector({
                      title: "Recurring Hotspot: Brigade Road Junction",
                      description: "4 incidents reported in 7 days. AI auto-recommendation: Deploy 2x 240L bins.",
                      status: "HIGH ACCUMULATION",
                      type: "hotspot"
                    });
                  }
                }}
                className={`text-[11px] font-bold px-2.5 py-1 rounded-lg transition-all flex items-center gap-1 ${
                  isSelected
                    ? "bg-[#2D6A4F] text-white shadow-sm border border-[#52B788]"
                    : "bg-[#1B2B22]/80 text-[#B7E4C7] hover:bg-[#2D6A4F]/50 border border-[#2D6A4F]/40"
                }`}
              >
                {filter === "HOTSPOTS" && <Flame className="w-3 h-3 text-orange-400" />}
                {filter === "CLEANED" && <CheckCircle className="w-3 h-3 text-emerald-400" />}
                {filter === "ACTIVE" && <Radio className="w-3 h-3 text-amber-400" />}
                {filter === "ALL" && <Layers className="w-3 h-3 text-white" />}
                {filter}
              </button>
            );
          })}
        </div>
      )}

      {/* Map Interactive Nodes */}
      <div className="absolute inset-0 z-10">
        {/* Hotspot Markers */}
        {selectedFilter === "HOTSPOTS" && (
          <div
            className="absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer z-20 group"
            style={{ left: "46%", top: "48%" }}
            onClick={() =>
              setSelectedInspector({
                title: "Recurring Hotspot: Brigade Road Corner",
                description: "4 reports this month • Heavy pedestrian & commercial wet waste stream.",
                status: "CRITICAL RECURRENCE",
                type: "hotspot"
              })
            }
          >
            <div className="relative flex items-center justify-center">
              <div className="absolute w-12 h-12 rounded-full bg-red-500/30 radar-ping" />
              <div className="w-8 h-8 rounded-full bg-red-600 text-white flex items-center justify-center shadow-lg border-2 border-white">
                <Flame className="w-4 h-4" />
              </div>
            </div>
          </div>
        )}

        {/* Worker Fleet Nodes */}
        {workers.map((worker) => {
          const x = lngToX(worker.longitude);
          const y = latToY(worker.latitude);
          return (
            <div
              key={worker.id}
              className="absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer z-20 group"
              style={{ left: `${x}%`, top: `${y}%` }}
              onClick={() =>
                setSelectedInspector({
                  title: `Sanitation Fleet: ${worker.name}`,
                  description: `${worker.ward} • ${worker.completedTasks} Tasks Completed • ${worker.phone}`,
                  status: worker.isAvailable ? "ON DUTY (AVAILABLE)" : "DISPATCHED (BUSY)",
                  type: "worker"
                })
              }
            >
              <div className="relative flex items-center justify-center">
                {worker.isAvailable && (
                  <div className="absolute w-8 h-8 rounded-full bg-[#52B788]/30 animate-ping" />
                )}
                <div
                  className={`w-7 h-7 rounded-full flex items-center justify-center shadow-md border border-white text-white ${
                    worker.isAvailable ? "bg-[#2D6A4F]" : "bg-amber-600"
                  }`}
                >
                  <Truck className="w-3.5 h-3.5" />
                </div>
              </div>
            </div>
          );
        })}

        {/* Ticket Markers */}
        {displayedTickets.map((ticket) => {
          const x = lngToX(ticket.longitude);
          const y = latToY(ticket.latitude);
          const isResolved =
            ticket.status === TicketStatus.COMPLETED || ticket.status === TicketStatus.VERIFIED;
          const isCritical = ticket.priority === Priority.CRITICAL;

          return (
            <div
              key={ticket.id}
              className="absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer z-20 group"
              style={{ left: `${x}%`, top: `${y}%` }}
              onClick={() => {
                setSelectedInspector({
                  title: `Ticket #${ticket.id}`,
                  description: `${ticket.address} • Assigned to ${ticket.workerName || "Sanitation Team"}`,
                  status: ticket.status,
                  type: "ticket"
                });
                if (onSelectTicket) onSelectTicket(ticket);
              }}
            >
              <div className="relative flex items-center justify-center">
                {activeTicket?.id === ticket.id && (
                  <div className="absolute w-10 h-10 rounded-full bg-amber-400/40 radar-ping" />
                )}
                <div
                  className={`w-8 h-8 rounded-full flex items-center justify-center shadow-lg border-2 border-white text-white ${
                    isResolved
                      ? "bg-emerald-600"
                      : isCritical
                      ? "bg-red-600"
                      : "bg-amber-500"
                  }`}
                >
                  <MapPin className="w-4 h-4" />
                </div>
              </div>
            </div>
          );
        })}

        {/* Reports markers if no tickets */}
        {tickets.length === 0 &&
          reports.map((report) => {
            const x = lngToX(report.longitude);
            const y = latToY(report.latitude);
            return (
              <div
                key={report.id}
                className="absolute transform -translate-x-1/2 -translate-y-1/2 cursor-pointer z-20 group"
                style={{ left: `${x}%`, top: `${y}%` }}
                onClick={() => {
                  setSelectedInspector({
                    title: `Waste Report: ${report.category}`,
                    description: `${report.address} (${report.ward})`,
                    status: report.status,
                    type: "report"
                  });
                  if (onSelectReport) onSelectReport(report);
                }}
              >
                <div className="w-7 h-7 rounded-full bg-[#1B4332] text-[#B7E4C7] flex items-center justify-center shadow-md border border-white">
                  <MapPin className="w-3.5 h-3.5" />
                </div>
              </div>
            );
          })}
      </div>

      {/* Bottom Inspector Detail Card */}
      {selectedInspector && (
        <div
          id="map-inspector-card"
          className="absolute bottom-3 left-3 right-3 z-30 bg-[#14231B]/95 backdrop-blur-md p-3 rounded-xl border border-[#2D6A4F] shadow-lg flex items-center justify-between gap-3 animate-in fade-in slide-in-from-bottom-2"
        >
          <div className="flex items-center gap-3">
            <div className="w-9 h-9 rounded-lg bg-[#2D6A4F] text-white flex items-center justify-center flex-shrink-0">
              {selectedInspector.type === "worker" ? (
                <Truck className="w-5 h-5" />
              ) : selectedInspector.type === "hotspot" ? (
                <Flame className="w-5 h-5 text-orange-300" />
              ) : (
                <MapPin className="w-5 h-5 text-[#86EFAC]" />
              )}
            </div>

            <div>
              <div className="flex items-center gap-2">
                <h4 className="text-xs font-bold text-white tracking-wide">
                  {selectedInspector.title}
                </h4>
                <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-[#2D6A4F] text-[#D8F3DC]">
                  {selectedInspector.status}
                </span>
              </div>
              <p className="text-[11px] text-[#A7F3D0] line-clamp-1">
                {selectedInspector.description}
              </p>
            </div>
          </div>

          <button
            id="close-map-inspector"
            onClick={() => setSelectedInspector(null)}
            className="text-[#9CA3AF] hover:text-white p-1 rounded-md transition-colors"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}
    </div>
  );
};
