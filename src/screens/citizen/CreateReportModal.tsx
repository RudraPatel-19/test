import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { WasteCategory, Priority } from "../../types";
import {
  Camera,
  Upload,
  Sparkles,
  MapPin,
  X,
  CheckCircle2,
  AlertCircle,
  Loader2,
  Coins
} from "lucide-react";

interface CreateReportModalProps {
  isOpen: boolean;
  onClose: () => void;
  onSuccess: (reportId: string) => void;
}

const SAMPLE_WASTE_PHOTOS = [
  {
    label: "Plastic Heap",
    url: "https://images.unsplash.com/photo-1532996122724-e3c354a0b15b?auto=format&fit=crop&w=600&q=80",
    desc: "Overfilled plastic bottles and packaging boxes behind commercial sidewalk."
  },
  {
    label: "Market Compost",
    url: "https://images.unsplash.com/photo-1611288875785-5a8db8d488e0?auto=format&fit=crop&w=600&q=80",
    desc: "Discarded vegetable waste and market organic scraps obstructing corner."
  },
  {
    label: "Construction Rubble",
    url: "https://images.unsplash.com/photo-1595278069441-2cf29f8005a4?auto=format&fit=crop&w=600&q=80",
    desc: "Concrete debris, bricks, and tiling waste left unattended by roadside."
  }
];

export const CreateReportModal: React.FC<CreateReportModalProps> = ({
  isOpen,
  onClose,
  onSuccess
}) => {
  const { submitReport } = useCivicLoop();

  const [imageUrl, setImageUrl] = useState<string>(SAMPLE_WASTE_PHOTOS[0].url);
  const [description, setDescription] = useState<string>(SAMPLE_WASTE_PHOTOS[0].desc);
  const [address, setAddress] = useState<string>("MG Road Metro Station (Exit Gate 2)");
  const [ward, setWard] = useState<string>("Ward 04");
  const [category, setCategory] = useState<WasteCategory>(WasteCategory.RECYCLABLE);
  const [isAnalyzing, setIsAnalyzing] = useState<boolean>(false);
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [aiPreview, setAiPreview] = useState<{
    category: WasteCategory;
    priority: Priority;
    trustScore: number;
    credits: number;
  } | null>({
    category: WasteCategory.RECYCLABLE,
    priority: Priority.HIGH,
    trustScore: 97,
    credits: 40
  });

  if (!isOpen) return null;

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onloadend = () => {
        setImageUrl(reader.result as string);
        triggerAiAnalysis(reader.result as string, description);
      };
      reader.readAsDataURL(file);
    }
  };

  const triggerAiAnalysis = async (img: string, desc: string) => {
    setIsAnalyzing(true);
    try {
      const res = await fetch("/api/gemini/analyze", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ imageBase64: img, description: desc, address })
      });
      if (res.ok) {
        const data = await res.json();
        setAiPreview({
          category: data.category || category,
          priority: data.priority || Priority.HIGH,
          trustScore: data.trustScore || 96,
          credits: data.suggestedCredits || 40
        });
        if (data.category) setCategory(data.category);
      }
    } catch (e) {
      // safe fallback
    } finally {
      setIsAnalyzing(false);
    }
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!description || !address) return;

    setIsSubmitting(true);
    try {
      const report = await submitReport({
        imageUrl,
        description,
        category,
        latitude: 12.9752 + (Math.random() - 0.5) * 0.006,
        longitude: 77.6045 + (Math.random() - 0.5) * 0.006,
        address,
        ward
      });
      onSuccess(report.id);
      onClose();
    } catch (err) {
      console.error(err);
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs overflow-y-auto">
      <div
        id="report-waste-modal"
        className="relative w-full max-w-2xl bg-white rounded-3xl shadow-2xl border border-[#E2ECE6] overflow-hidden my-8 animate-in fade-in zoom-in-95 duration-200"
      >
        {/* Modal Header */}
        <div className="bg-[#1B4332] text-white p-6 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-[#2D6A4F] flex items-center justify-center border border-[#52B788]/40">
              <Camera className="w-5 h-5 text-[#D8F3DC]" />
            </div>
            <div>
              <h2 className="text-lg font-bold">Snap & Report Waste Site</h2>
              <p className="text-xs text-[#B7E4C7]">
                Autonomous AI Validation & Instant Fleet Dispatch
              </p>
            </div>
          </div>

          <button
            id="close-report-modal"
            onClick={onClose}
            className="w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-colors cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>

        {/* Modal Form */}
        <form onSubmit={handleSubmit} className="p-6 space-y-5">
          {/* Photo Preview & Sample Selector */}
          <div className="space-y-3">
            <label className="block text-xs font-bold text-[#1B4332] uppercase tracking-wider">
              Waste Evidence Photograph (Geo-Anchored)
            </label>

            <div className="relative h-48 rounded-2xl overflow-hidden border-2 border-dashed border-[#B7E4C7] bg-[#F7FAF8] flex items-center justify-center group">
              {imageUrl ? (
                <>
                  <img
                    src={imageUrl}
                    alt="Waste Capture"
                    className="w-full h-full object-cover"
                  />
                  <div className="absolute inset-0 bg-black/30 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center gap-3">
                    <label className="px-3 py-1.5 rounded-lg bg-white text-[#1B4332] font-bold text-xs cursor-pointer shadow-md flex items-center gap-1.5 hover:bg-gray-100">
                      <Upload className="w-4 h-4" /> Change Photo
                      <input
                        type="file"
                        accept="image/*"
                        onChange={handleFileUpload}
                        className="hidden"
                      />
                    </label>
                  </div>
                </>
              ) : (
                <label className="flex flex-col items-center gap-2 cursor-pointer text-[#52796F]">
                  <Camera className="w-8 h-8 text-[#2D6A4F]" />
                  <span className="text-xs font-bold">Tap to Take Photo or Upload</span>
                  <input
                    type="file"
                    accept="image/*"
                    onChange={handleFileUpload}
                    className="hidden"
                  />
                </label>
              )}

              {/* Geo Watermark */}
              <div className="absolute bottom-2 left-2 bg-[#14231B]/90 backdrop-blur-xs px-2.5 py-1 rounded-md text-[10px] text-white flex items-center gap-1.5 border border-[#2D6A4F]">
                <MapPin className="w-3 h-3 text-[#52B788]" />
                <span>12.9752°N, 77.6045°E • Ward 04</span>
              </div>
            </div>

            {/* Quick Demo Sample Photos */}
            <div className="flex items-center gap-2 pt-1">
              <span className="text-[11px] font-bold text-[#52796F]">Quick Samples:</span>
              {SAMPLE_WASTE_PHOTOS.map((sample, idx) => (
                <button
                  key={idx}
                  type="button"
                  onClick={() => {
                    setImageUrl(sample.url);
                    setDescription(sample.desc);
                    triggerAiAnalysis(sample.url, sample.desc);
                  }}
                  className={`text-[11px] font-semibold px-2.5 py-1 rounded-lg border transition-all cursor-pointer ${
                    imageUrl === sample.url
                      ? "bg-[#1B4332] text-white border-[#1B4332]"
                      : "bg-[#F1F6F3] text-[#2D6A4F] border-[#D8E5DD] hover:bg-[#E2ECE6]"
                  }`}
                >
                  {sample.label}
                </button>
              ))}
            </div>
          </div>

          {/* Real-time Gemini AI Validation Preview Badge */}
          <div className="p-4 rounded-2xl bg-gradient-to-r from-[#E8F5E9] to-[#F1F8F4] border border-[#C8E6C9] space-y-2">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Sparkles className="w-4 h-4 text-[#2D6A4F]" />
                <span className="text-xs font-bold text-[#1B4332] uppercase tracking-wide">
                  Gemini Flash Visual Waste Classifier
                </span>
              </div>
              {isAnalyzing && (
                <span className="flex items-center gap-1 text-xs text-[#2D6A4F] font-bold">
                  <Loader2 className="w-3.5 h-3.5 animate-spin" /> Analyzing...
                </span>
              )}
            </div>

            {aiPreview && (
              <div className="grid grid-cols-3 gap-3 pt-1 text-center">
                <div className="p-2 rounded-xl bg-white border border-[#D8E5DD]">
                  <p className="text-[10px] text-[#52796F] font-bold">DETECTED TYPE</p>
                  <p className="text-xs font-bold text-[#1B4332] mt-0.5">{aiPreview.category}</p>
                </div>

                <div className="p-2 rounded-xl bg-white border border-[#D8E5DD]">
                  <p className="text-[10px] text-[#52796F] font-bold">CIVIC TRUST</p>
                  <p className="text-xs font-bold text-[#2D6A4F] mt-0.5">{aiPreview.trustScore}% Verified</p>
                </div>

                <div className="p-2 rounded-xl bg-white border border-[#D8E5DD]">
                  <p className="text-[10px] text-[#52796F] font-bold">CREDITS REWARD</p>
                  <p className="text-xs font-bold text-[#D97706] mt-0.5 flex items-center justify-center gap-1">
                    <Coins className="w-3 h-3 text-[#FBBF24]" /> +{aiPreview.credits} pts
                  </p>
                </div>
              </div>
            )}
          </div>

          {/* Description */}
          <div className="space-y-1.5">
            <label className="block text-xs font-bold text-[#1B4332]">
              Description / Specific Landmark Details
            </label>
            <textarea
              value={description}
              onChange={(e) => setDescription(e.target.value)}
              rows={2}
              required
              placeholder="e.g. Broken tiles, cardboard boxes blocking pedestrian path..."
              className="w-full px-3.5 py-2.5 rounded-xl border border-[#D8E5DD] focus:border-[#2D6A4F] focus:ring-1 focus:ring-[#2D6A4F] outline-none text-sm text-[#1B4332]"
            />
          </div>

          {/* Location and Ward */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-1.5">
              <label className="block text-xs font-bold text-[#1B4332]">
                Location Address / Street Landmark
              </label>
              <input
                type="text"
                value={address}
                onChange={(e) => setAddress(e.target.value)}
                required
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#D8E5DD] focus:border-[#2D6A4F] focus:ring-1 focus:ring-[#2D6A4F] outline-none text-sm text-[#1B4332]"
              />
            </div>

            <div className="space-y-1.5">
              <label className="block text-xs font-bold text-[#1B4332]">
                Municipal Ward Jurisdiction
              </label>
              <select
                value={ward}
                onChange={(e) => setWard(e.target.value)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#D8E5DD] focus:border-[#2D6A4F] focus:ring-1 focus:ring-[#2D6A4F] outline-none text-sm text-[#1B4332] bg-white"
              >
                <option value="Ward 04">Ward 04 (Indiranagar / MG Road)</option>
                <option value="Ward 02">Ward 02 (Koramangala)</option>
                <option value="Ward 01">Ward 01 (Central Business Dist.)</option>
                <option value="Ward 08">Ward 08 (Whitefield)</option>
              </select>
            </div>
          </div>

          {/* Submit Button */}
          <div className="pt-2 flex items-center justify-end gap-3">
            <button
              type="button"
              onClick={onClose}
              className="px-5 py-2.5 rounded-xl border border-[#D8E5DD] text-xs font-bold text-[#52796F] hover:bg-gray-100 transition-colors cursor-pointer"
            >
              Cancel
            </button>

            <button
              type="submit"
              disabled={isSubmitting}
              id="btn-submit-report-action"
              className="px-6 py-2.5 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white text-xs font-bold flex items-center gap-2 shadow-md transition-all cursor-pointer disabled:opacity-50"
            >
              {isSubmitting ? (
                <>
                  <Loader2 className="w-4 h-4 animate-spin" /> Dispatching Sanitation Fleet...
                </>
              ) : (
                <>
                  <CheckCircle2 className="w-4 h-4 text-[#86EFAC]" /> Submit & Auto-Dispatch (+40 pts)
                </>
              )}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
