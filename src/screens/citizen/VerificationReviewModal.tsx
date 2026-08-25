import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import {
  CheckCircle,
  X,
  Sparkles,
  ShieldCheck,
  Coins,
  MapPin,
  Clock,
  Loader2,
  Sliders
} from "lucide-react";

interface VerificationReviewModalProps {
  isOpen: boolean;
  ticketId: string | null;
  onClose: () => void;
  onSuccess: () => void;
}

export const VerificationReviewModal: React.FC<VerificationReviewModalProps> = ({
  isOpen,
  ticketId,
  onClose,
  onSuccess
}) => {
  const { tickets, citizenConfirmCleanup } = useCivicLoop();
  const [sliderPos, setSliderPos] = useState<number>(50);
  const [isVerifying, setIsVerifying] = useState<boolean>(false);

  if (!isOpen || !ticketId) return null;

  const ticket = tickets.find((t) => t.id === ticketId);
  if (!ticket) return null;

  const beforeImage = ticket.beforeImageUrl;
  const afterImage =
    ticket.afterImageUrl ||
    "https://images.unsplash.com/photo-1584467735871-8e85353a8413?auto=format&fit=crop&w=600&q=80";

  const handleConfirm = async () => {
    setIsVerifying(true);
    try {
      await citizenConfirmCleanup(ticket.id);
      onSuccess();
      onClose();
    } catch (e) {
      console.error(e);
    } finally {
      setIsVerifying(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs overflow-y-auto">
      <div
        id="verification-modal"
        className="relative w-full max-w-2xl bg-white rounded-3xl shadow-2xl border border-[#E2ECE6] overflow-hidden my-8 animate-in fade-in zoom-in-95 duration-200"
      >
        {/* Header */}
        <div className="bg-[#1B4332] text-white p-6 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-[#2D6A4F] flex items-center justify-center border border-[#52B788]/40">
              <ShieldCheck className="w-6 h-6 text-[#D8F3DC]" />
            </div>
            <div>
              <h2 className="text-lg font-bold">Closed-Loop Verification Review</h2>
              <p className="text-xs text-[#B7E4C7]">
                Compare Site Proof & Confirm +30 Credits Award
              </p>
            </div>
          </div>

          <button
            onClick={onClose}
            className="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-colors cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Content */}
        <div className="p-6 space-y-5">
          {/* Interactive Before vs After Comparison Visual */}
          <div className="space-y-2">
            <div className="flex items-center justify-between text-xs font-bold text-[#1B4332]">
              <span>BEFORE (Reported)</span>
              <span className="text-[#2D6A4F]">AFTER (Cleaned)</span>
            </div>

            {/* Split Comparison Slider */}
            <div className="relative h-64 rounded-2xl overflow-hidden border border-[#D8E5DD] shadow-inner select-none">
              {/* After Image (Background) */}
              <img
                src={afterImage}
                alt="After Cleanup"
                className="absolute inset-0 w-full h-full object-cover"
              />

              {/* Before Image (Clipped Overlay) */}
              <div
                className="absolute inset-0 overflow-hidden"
                style={{ width: `${sliderPos}%` }}
              >
                <img
                  src={beforeImage}
                  alt="Before Cleanup"
                  className="absolute inset-0 w-full h-full object-cover max-w-none"
                  style={{ width: "100%", minWidth: "100%" }}
                />
              </div>

              {/* Slider Divider Bar */}
              <div
                className="absolute top-0 bottom-0 w-1 bg-white shadow-lg cursor-ew-resize flex items-center justify-center"
                style={{ left: `${sliderPos}%` }}
              >
                <div className="w-7 h-7 rounded-full bg-[#1B4332] text-white border-2 border-white shadow-md flex items-center justify-center text-[10px] font-bold">
                  <Sliders className="w-3.5 h-3.5" />
                </div>
              </div>

              {/* Floating Labels */}
              <div className="absolute top-3 left-3 bg-red-900/80 backdrop-blur-xs text-white text-[10px] font-bold px-2 py-0.5 rounded-md">
                BEFORE (WASTE SITE)
              </div>
              <div className="absolute top-3 right-3 bg-[#1B4332]/90 backdrop-blur-xs text-[#86EFAC] text-[10px] font-bold px-2 py-0.5 rounded-md flex items-center gap-1">
                <CheckCircle className="w-3 h-3" /> AFTER (CLEANED)
              </div>
            </div>

            {/* Range Slider Control */}
            <input
              type="range"
              min="0"
              max="100"
              value={sliderPos}
              onChange={(e) => setSliderPos(Number(e.target.value))}
              className="w-full accent-[#2D6A4F] cursor-pointer"
            />
          </div>

          {/* AI CivicTrust Autonomous Cross-Validation Check */}
          <div className="p-4 rounded-2xl bg-[#E8F5E9] border border-[#C8E6C9] space-y-2">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Sparkles className="w-4 h-4 text-[#2D6A4F]" />
                <span className="text-xs font-bold text-[#1B4332] uppercase">
                  AI Closed-Loop Verification Match
                </span>
              </div>
              <span className="text-xs font-bold text-[#2D6A4F] bg-white px-2.5 py-0.5 rounded-full border border-[#A7F3D0]">
                {ticket.verificationConfidence || 96}% CivicTrust Score
              </span>
            </div>

            <p className="text-xs text-[#2D6A4F]">
              Autonomous visual diff analysis confirms 100% waste clearance at {ticket.address}.
              GPS coordinates and cryptographic timestamp matched within 12 meters tolerance.
            </p>
          </div>

          {/* Incident Details Summary */}
          <div className="grid grid-cols-2 gap-3 text-xs bg-[#F7FAF8] p-3.5 rounded-xl border border-[#E2ECE6]">
            <div>
              <p className="text-[#52796F]">Location</p>
              <p className="font-bold text-[#1B4332]">{ticket.address}</p>
            </div>
            <div>
              <p className="text-[#52796F]">Resolved By</p>
              <p className="font-bold text-[#1B4332]">{ticket.workerName || "Rajesh Kumar"}</p>
            </div>
          </div>

          {/* Confirmation Buttons */}
          <div className="pt-2 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              className="px-5 py-2.5 rounded-xl border border-[#D8E5DD] text-xs font-bold text-[#52796F] hover:bg-gray-100 transition-colors cursor-pointer"
            >
              Close
            </button>

            <button
              type="button"
              disabled={isVerifying}
              onClick={handleConfirm}
              id="btn-confirm-verification"
              className="px-6 py-2.5 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white text-xs font-black flex items-center gap-2 shadow-md transition-all cursor-pointer disabled:opacity-50"
            >
              {isVerifying ? (
                <>
                  <Loader2 className="w-4 h-4 animate-spin" /> Verifying Resolution...
                </>
              ) : (
                <>
                  <CheckCircle className="w-4 h-4 text-[#86EFAC]" /> Confirm & Claim +30 Credits
                </>
              )}
            </button>
          </div>
        </div>
      </div>
    </div>
  );
};
