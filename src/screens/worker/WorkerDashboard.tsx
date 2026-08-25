import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { SmartCityMap } from "../../components/SmartCityMap";
import { TicketStatus, Priority, CATEGORY_INFO } from "../../types";
import {
  Truck,
  CheckCircle,
  Clock,
  MapPin,
  Camera,
  Upload,
  Phone,
  ShieldCheck,
  Award,
  AlertTriangle,
  Play,
  ArrowRight,
  Sparkles,
  Loader2
} from "lucide-react";

const SAMPLE_AFTER_PHOTOS = [
  "https://images.unsplash.com/photo-1584467735871-8e85353a8413?auto=format&fit=crop&w=600&q=80",
  "https://images.unsplash.com/photo-1596207891396-2246a4804bb6?auto=format&fit=crop&w=600&q=80"
];

export const WorkerDashboard: React.FC = () => {
  const { currentUser, tickets, workers, updateTicketStatus, submitWorkerCleanup } = useCivicLoop();
  const [isOnDuty, setIsOnDuty] = useState<boolean>(true);
  const [isCapturingAfter, setIsCapturingAfter] = useState<boolean>(false);
  const [afterPhotoUrl, setAfterPhotoUrl] = useState<string>(SAMPLE_AFTER_PHOTOS[0]);
  const [isSubmittingCleanup, setIsSubmittingCleanup] = useState<boolean>(false);

  // Active ticket assigned to this worker or unassigned in queue
  const currentWorker = workers.find((w) => w.name === currentUser.name) || workers[0];
  const activeTicket =
    tickets.find(
      (t) =>
        t.status !== TicketStatus.COMPLETED &&
        t.status !== TicketStatus.VERIFIED &&
        (t.workerId === currentWorker.id || !t.workerId)
    ) || tickets[0];

  const handleStepAction = async (nextStatus: TicketStatus) => {
    if (!activeTicket) return;
    updateTicketStatus(activeTicket.id, nextStatus);
  };

  const handleCompleteCleanup = async () => {
    if (!activeTicket) return;
    setIsSubmittingCleanup(true);
    try {
      await submitWorkerCleanup(activeTicket.id, afterPhotoUrl);
      setIsCapturingAfter(false);
    } catch (e) {
      console.error(e);
    } finally {
      setIsSubmittingCleanup(false);
    }
  };

  const handlePhotoUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        setAfterPhotoUrl(reader.result as string);
      };
      reader.readAsDataURL(file);
    }
  };

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Worker Header Hero */}
      <div className="bg-gradient-to-r from-[#1B4332] via-[#2D6A4F] to-[#143225] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/30">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="flex items-center gap-4">
            <div className="w-16 h-16 rounded-2xl bg-[#142D21] border-2 border-[#52B788]/40 flex items-center justify-center font-black text-2xl text-[#86EFAC] shadow-inner">
              {currentUser.name.charAt(0)}
            </div>
            <div className="space-y-1">
              <div className="flex items-center gap-2">
                <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC]">
                  Fleet Unit #04-Alpha
                </span>
                <span className="text-xs text-[#B7E4C7]">• {currentUser.assignedWard || "Ward 04"}</span>
              </div>
              <h1 className="text-2xl font-black">{currentUser.name}</h1>
              <p className="text-xs text-[#A7F3D0]">
                Senior Sanitation Specialist • Municipal Rapid Waste Response
              </p>
            </div>
          </div>

          {/* On-Duty Status Switch & Stats */}
          <div className="flex items-center gap-4 bg-[#142D21]/90 backdrop-blur-md p-4 rounded-2xl border border-[#52B788]/30">
            <div className="text-center px-2">
              <p className="text-[10px] font-bold text-[#B7E4C7] uppercase">Shift Status</p>
              <button
                onClick={() => setIsOnDuty(!isOnDuty)}
                className={`mt-1 text-xs font-black px-3 py-1 rounded-lg flex items-center gap-1.5 transition-all cursor-pointer ${
                  isOnDuty
                    ? "bg-[#2D6A4F] text-white border border-[#52B788]"
                    : "bg-gray-700 text-gray-300"
                }`}
              >
                <span className={`w-2 h-2 rounded-full ${isOnDuty ? "bg-[#86EFAC] animate-ping" : "bg-gray-400"}`} />
                {isOnDuty ? "ON DUTY" : "OFF DUTY"}
              </button>
            </div>

            <div className="h-8 w-px bg-[#2D6A4F]" />

            <div className="text-center px-2">
              <p className="text-[10px] font-bold text-[#B7E4C7] uppercase">Cleanups</p>
              <p className="text-xl font-black text-white mt-0.5">{currentWorker.completedTasks}</p>
            </div>

            <div className="h-8 w-px bg-[#2D6A4F]" />

            <div className="text-center px-2">
              <p className="text-[10px] font-bold text-[#B7E4C7] uppercase">Avg Response</p>
              <p className="text-xl font-black text-[#FBBF24] mt-0.5">
                {currentWorker.avgResponseTimeMinutes}m
              </p>
            </div>
          </div>
        </div>
      </div>

      {/* Main Active Dispatch & Navigation */}
      {activeTicket ? (
        <div className="grid lg:grid-cols-3 gap-6">
          {/* Left 2 Cols: Operational Work Order */}
          <div className="lg:col-span-2 space-y-6">
            <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-5">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <span className="w-2.5 h-2.5 rounded-full bg-amber-500 animate-ping" />
                  <h2 className="text-base font-bold text-[#1B4332]">
                    Active Operational Work Order #{activeTicket.id}
                  </h2>
                </div>

                <span
                  className="text-xs font-bold px-3 py-1 rounded-full uppercase"
                  style={{
                    backgroundColor: CATEGORY_INFO[activeTicket.category]?.bg,
                    color: CATEGORY_INFO[activeTicket.category]?.color
                  }}
                >
                  {activeTicket.category} • {activeTicket.priority} Priority
                </span>
              </div>

              {/* Location Landmark & Citizen Call */}
              <div className="p-4 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] flex flex-col sm:flex-row sm:items-center justify-between gap-4">
                <div className="space-y-1">
                  <div className="flex items-center gap-2 text-xs text-[#52796F]">
                    <MapPin className="w-3.5 h-3.5 text-[#2D6A4F]" />
                    <span>{activeTicket.ward} Jurisdiction</span>
                  </div>
                  <h3 className="font-extrabold text-base text-[#1B4332]">
                    {activeTicket.address}
                  </h3>
                  <p className="text-xs text-[#52796F]">
                    Reported by: <strong>{activeTicket.citizenName}</strong>
                  </p>
                </div>

                <a
                  href="tel:+919876543210"
                  className="px-4 py-2 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white font-bold text-xs flex items-center justify-center gap-2 shadow-xs transition-all w-fit"
                >
                  <Phone className="w-3.5 h-3.5" /> Call Citizen
                </a>
              </div>

              {/* Live Dispatch Step Progress Controls */}
              <div className="space-y-3">
                <p className="text-xs font-bold text-[#52796F] uppercase tracking-wider">
                  Operational Step Workflow
                </p>

                <div className="grid grid-cols-1 sm:grid-cols-4 gap-2.5">
                  <button
                    onClick={() => handleStepAction(TicketStatus.EN_ROUTE)}
                    className={`p-3 rounded-xl text-xs font-bold text-left transition-all border cursor-pointer ${
                      activeTicket.status === TicketStatus.EN_ROUTE
                        ? "bg-[#1B4332] text-white border-[#1B4332] shadow-sm"
                        : "bg-[#F7FAF8] text-[#52796F] border-[#E2ECE6] hover:bg-[#E8F5E9]"
                    }`}
                  >
                    <span className="block text-[10px] opacity-75">STEP 1</span>
                    1. En Route 🚚
                  </button>

                  <button
                    onClick={() => handleStepAction(TicketStatus.ARRIVED)}
                    className={`p-3 rounded-xl text-xs font-bold text-left transition-all border cursor-pointer ${
                      activeTicket.status === TicketStatus.ARRIVED
                        ? "bg-[#1B4332] text-white border-[#1B4332] shadow-sm"
                        : "bg-[#F7FAF8] text-[#52796F] border-[#E2ECE6] hover:bg-[#E8F5E9]"
                    }`}
                  >
                    <span className="block text-[10px] opacity-75">STEP 2</span>
                    2. Arrived at Site 📍
                  </button>

                  <button
                    onClick={() => handleStepAction(TicketStatus.IN_PROGRESS)}
                    className={`p-3 rounded-xl text-xs font-bold text-left transition-all border cursor-pointer ${
                      activeTicket.status === TicketStatus.IN_PROGRESS
                        ? "bg-[#1B4332] text-white border-[#1B4332] shadow-sm"
                        : "bg-[#F7FAF8] text-[#52796F] border-[#E2ECE6] hover:bg-[#E8F5E9]"
                    }`}
                  >
                    <span className="block text-[10px] opacity-75">STEP 3</span>
                    3. Cleaning In Progress 🧹
                  </button>

                  <button
                    onClick={() => setIsCapturingAfter(true)}
                    className={`p-3 rounded-xl text-xs font-bold text-left transition-all border cursor-pointer ${
                      activeTicket.status === TicketStatus.COMPLETED
                        ? "bg-emerald-700 text-white border-emerald-700 shadow-sm"
                        : "bg-[#E8F5E9] text-[#1B4332] border-[#C8E6C9] hover:bg-[#C8E6C9]"
                    }`}
                  >
                    <span className="block text-[10px] opacity-75">STEP 4</span>
                    4. Capture Proof 📸
                  </button>
                </div>
              </div>

              {/* Map Route */}
              <div className="space-y-2">
                <p className="text-xs font-bold text-[#52796F] uppercase tracking-wider">
                  Target Geolocation GPS Map
                </p>
                <SmartCityMap
                  tickets={[activeTicket]}
                  workers={[currentWorker]}
                  activeTicket={activeTicket}
                  height="260px"
                />
              </div>
            </div>
          </div>

          {/* Right Col: Evidence & Verification Capture */}
          <div className="space-y-6">
            {/* Before Evidence */}
            <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-3">
              <h3 className="text-xs font-bold text-[#1B4332] uppercase tracking-wider">
                Original Waste Photograph
              </h3>
              <div className="relative rounded-2xl overflow-hidden border border-[#D8E5DD] aspect-video">
                <img
                  src={activeTicket.beforeImageUrl}
                  alt="Before Site"
                  className="w-full h-full object-cover"
                />
                <span className="absolute top-2 left-2 bg-red-900/80 text-white text-[10px] font-bold px-2 py-0.5 rounded-md">
                  BEFORE CLEANUP
                </span>
              </div>
            </div>

            {/* Complete Cleanup & Upload After Evidence */}
            <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
              <div className="flex items-center gap-2">
                <Camera className="w-5 h-5 text-[#2D6A4F]" />
                <h3 className="font-bold text-sm text-[#1B4332]">
                  Post-Cleanup Proof Recording
                </h3>
              </div>

              <div className="relative rounded-2xl overflow-hidden border-2 border-dashed border-[#52B788] bg-[#F7FAF8] aspect-video flex items-center justify-center">
                {afterPhotoUrl ? (
                  <>
                    <img
                      src={afterPhotoUrl}
                      alt="Cleaned Site Proof"
                      className="w-full h-full object-cover"
                    />
                    <div className="absolute inset-0 bg-black/40 opacity-0 hover:opacity-100 transition-opacity flex items-center justify-center">
                      <label className="px-3 py-1.5 rounded-lg bg-white text-[#1B4332] font-bold text-xs cursor-pointer shadow-md flex items-center gap-1.5">
                        <Upload className="w-3.5 h-3.5" /> Upload Live Shot
                        <input
                          type="file"
                          accept="image/*"
                          onChange={handlePhotoUpload}
                          className="hidden"
                        />
                      </label>
                    </div>
                  </>
                ) : (
                  <label className="flex flex-col items-center gap-2 cursor-pointer text-[#52796F]">
                    <Camera className="w-7 h-7 text-[#2D6A4F]" />
                    <span className="text-xs font-bold">Upload After-Cleanup Photo</span>
                    <input
                      type="file"
                      accept="image/*"
                      onChange={handlePhotoUpload}
                      className="hidden"
                    />
                  </label>
                )}
              </div>

              {/* Sample Photo Switcher */}
              <div className="flex items-center gap-2">
                <span className="text-[10px] font-bold text-[#52796F]">Sample Proof:</span>
                {SAMPLE_AFTER_PHOTOS.map((sample, idx) => (
                  <button
                    key={idx}
                    type="button"
                    onClick={() => setAfterPhotoUrl(sample)}
                    className={`text-[10px] font-bold px-2 py-0.5 rounded border transition-all cursor-pointer ${
                      afterPhotoUrl === sample
                        ? "bg-[#1B4332] text-white border-[#1B4332]"
                        : "bg-white text-[#52796F] border-[#D8E5DD]"
                    }`}
                  >
                    Clean Site #{idx + 1}
                  </button>
                ))}
              </div>

              <button
                disabled={isSubmittingCleanup}
                onClick={handleCompleteCleanup}
                className="w-full py-3 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white font-black text-xs flex items-center justify-center gap-2 shadow-md transition-all cursor-pointer disabled:opacity-50"
              >
                {isSubmittingCleanup ? (
                  <>
                    <Loader2 className="w-4 h-4 animate-spin" /> Verifying Proof & Closing Loop...
                  </>
                ) : (
                  <>
                    <CheckCircle className="w-4 h-4 text-[#86EFAC]" />
                    Submit Clean Evidence & Complete Order
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      ) : (
        <div className="bg-white rounded-3xl p-12 text-center border border-[#E2ECE6] space-y-3">
          <CheckCircle className="w-12 h-12 text-[#2D6A4F] mx-auto" />
          <h3 className="font-bold text-base text-[#1B4332]">All Work Orders Resolved!</h3>
          <p className="text-xs text-[#52796F]">
            Ward 04 is currently 100% clean. Stand by for automated citizen reports.
          </p>
        </div>
      )}

      {/* Ward Task Queue Table */}
      <div className="bg-white rounded-3xl border border-[#E2ECE6] overflow-hidden shadow-sm">
        <div className="p-5 bg-[#F7FAF8] border-b border-[#E2ECE6] flex items-center justify-between">
          <h3 className="font-bold text-xs text-[#1B4332] uppercase tracking-wider">
            Ward 04 Sanitation Dispatch Queue
          </h3>
          <span className="text-xs text-[#52796F]">{tickets.length} Incidents</span>
        </div>

        <div className="divide-y divide-[#E2ECE6]">
          {tickets.map((ticket) => (
            <div
              key={ticket.id}
              className="p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4 hover:bg-[#F7FAF8] transition-colors"
            >
              <div className="flex items-center gap-3.5">
                <img
                  src={ticket.beforeImageUrl}
                  alt={ticket.address}
                  className="w-12 h-12 rounded-xl object-cover border border-[#D8E5DD]"
                />
                <div>
                  <div className="flex items-center gap-2">
                    <span className="text-xs font-bold text-[#1B4332]">{ticket.address}</span>
                    <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-[#E8F5E9] text-[#2D6A4F]">
                      {ticket.category}
                    </span>
                  </div>
                  <p className="text-[11px] text-[#52796F]">
                    Assigned: {ticket.workerName || "Unassigned"} • {ticket.distanceKm} km away
                  </p>
                </div>
              </div>

              <div className="flex items-center gap-3">
                <span
                  className={`text-[10px] font-bold px-2.5 py-1 rounded-full ${
                    ticket.status === TicketStatus.COMPLETED || ticket.status === TicketStatus.VERIFIED
                      ? "bg-[#E8F5E9] text-[#2D6A4F]"
                      : "bg-[#FEF3C7] text-[#92400E]"
                  }`}
                >
                  {ticket.status.replace(/_/g, " ")}
                </span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
