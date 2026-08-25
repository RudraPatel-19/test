import React, { useState, useEffect, useRef } from "react";
import {
  Camera,
  Upload,
  Sparkles,
  ArrowLeft,
  RefreshCw,
  MapPin,
  CheckCircle2,
  AlertCircle,
  HelpCircle,
  Clock,
  ChevronRight,
  X,
  Recycle,
  TreePine,
  Zap,
  AlertTriangle,
  FileText,
  ShieldAlert,
  Trash2
} from "lucide-react";

interface ClassificationResult {
  id?: string;
  category: string;
  item: string;
  confidence?: number;
  disposalType: string;
  disposalInstruction: string;
  imageUrl?: string;
  createdAt?: string;
}

interface ClassifyWasteViewProps {
  onBack: () => void;
  onNavigateToExplore?: (category?: string) => void;
}

const CATEGORY_OPTIONS = [
  { category: "plastic", label: "Plastic", example: "Bottles, containers, bags", icon: Recycle, color: "#166534", bg: "#E8F8EE" },
  { category: "paper", label: "Paper & Cardboard", example: "Boxes, newspapers, office paper", icon: FileText, color: "#166534", bg: "#E8F8EE" },
  { category: "glass", label: "Glass", example: "Bottles, jars, glassware", icon: Recycle, color: "#166534", bg: "#E8F8EE" },
  { category: "metal", label: "Metal", example: "Aluminum cans, tins, scrap metal", icon: Recycle, color: "#166534", bg: "#E8F8EE" },
  { category: "organic", label: "Organic / Compost", example: "Food scraps, fruit peels, yard waste", icon: TreePine, color: "#0F766E", bg: "#E6F4F1" },
  { category: "e_waste", label: "E-Waste / Electronics", example: "Batteries, chargers, appliances", icon: Zap, color: "#D97706", bg: "#FEF3C7" },
  { category: "hazardous", label: "Hazardous Waste", example: "Paint, chemicals, batteries, motor oil", icon: AlertTriangle, color: "#DC2626", bg: "#FEE2E2" },
  { category: "sanitary", label: "Sanitary Waste", example: "Diapers, hygiene items, wipes", icon: ShieldAlert, color: "#D97706", bg: "#FEF3C7" },
  { category: "general", label: "General Municipal Waste", example: "Non-recyclable mixed landfill waste", icon: Trash2, color: "#647067", bg: "#F1F5F2" }
];

export const ClassifyWasteView: React.FC<ClassifyWasteViewProps> = ({
  onBack,
  onNavigateToExplore
}) => {
  const [selectedImage, setSelectedImage] = useState<string | null>(null);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);
  const [status, setStatus] = useState<"idle" | "selected" | "analyzing" | "success" | "error">("idle");
  const [analysisStep, setAnalysisStep] = useState<string>("Identifying material...");
  const [result, setResult] = useState<ClassificationResult | null>(null);
  const [errorMessage, setErrorMessage] = useState<string>("");
  const [recentClassifications, setRecentClassifications] = useState<ClassificationResult[]>([]);
  const [showManualPicker, setShowManualPicker] = useState<boolean>(false);
  const [offlineSaved, setOfflineSaved] = useState<boolean>(false);

  const fileInputRef = useRef<HTMLInputElement>(null);

  // Fetch real recent classifications from backend on mount
  useEffect(() => {
    fetchRecentClassifications();
  }, []);

  const fetchRecentClassifications = async () => {
    try {
      const res = await fetch("/api/waste/classifications/recent");
      if (res.ok) {
        const json = await res.json();
        if (json.success && Array.isArray(json.data)) {
          setRecentClassifications(json.data);
        }
      }
    } catch (e) {
      console.warn("Failed to load recent classifications:", e);
    }
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = () => {
        setSelectedImage(reader.result as string);
        setSelectedFile(file);
        setStatus("selected");
        setErrorMessage("");
        setOfflineSaved(false);
      };
      reader.readAsDataURL(file);
    }
  };

  const handleClassify = async () => {
    if (!selectedImage && !selectedFile) return;

    setStatus("analyzing");
    setAnalysisStep("Identifying material...");

    const t1 = setTimeout(() => setAnalysisStep("Checking waste category..."), 700);
    const t2 = setTimeout(() => setAnalysisStep("Preparing disposal guidance..."), 1400);

    try {
      const formData = new FormData();
      if (selectedFile) {
        formData.append("image", selectedFile);
      } else if (selectedImage) {
        formData.append("imageBase64", selectedImage);
      }

      const response = await fetch("/api/waste/classify", {
        method: "POST",
        body: selectedFile ? formData : JSON.stringify({ imageBase64: selectedImage }),
        headers: selectedFile ? undefined : { "Content-Type": "application/json" }
      });

      clearTimeout(t1);
      clearTimeout(t2);

      if (response.ok) {
        const json = await response.json();
        if (json.success) {
          const resObj: ClassificationResult = {
            id: json.id,
            category: json.classification?.category || "unknown",
            item: json.classification?.item || "Unknown waste item",
            confidence: json.classification?.confidence,
            disposalType: json.disposal?.type || "unknown",
            disposalInstruction: json.disposal?.instruction || "Place in standard segregated municipal disposal bin.",
            imageUrl: selectedImage || undefined,
            createdAt: json.createdAt || new Date().toISOString()
          };
          setResult(resObj);
          setStatus("success");
          fetchRecentClassifications();
          return;
        }
      }

      const errJson = await response.json().catch(() => ({}));
      setErrorMessage(errJson.error || "We couldn't classify this image. Please try again.");
      setStatus("error");
    } catch (err: any) {
      clearTimeout(t1);
      clearTimeout(t2);
      setErrorMessage("No internet connection or server unavailable. Your image could not be analyzed right now.");
      setStatus("error");
    }
  };

  const handleReset = () => {
    setSelectedImage(null);
    setSelectedFile(null);
    setStatus("idle");
    setResult(null);
    setErrorMessage("");
    setOfflineSaved(false);
    setShowManualPicker(false);
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const handleSelectManual = (category: string, item: string) => {
    const matched = CATEGORY_OPTIONS.find((c) => c.category === category);
    const manualResult: ClassificationResult = {
      id: "man_" + Date.now(),
      category: category,
      item: item,
      confidence: 1.0,
      disposalType: category === "plastic" || category === "paper" || category === "glass" || category === "metal"
        ? "recyclable"
        : category === "organic"
        ? "organic"
        : category === "e_waste"
        ? "e_waste"
        : category === "hazardous"
        ? "hazardous"
        : category === "sanitary"
        ? "sanitary"
        : "general",
      disposalInstruction: `Place in the designated ${matched?.label || category} municipal stream.`,
      imageUrl: selectedImage || undefined,
      createdAt: new Date().toISOString()
    };
    setResult(manualResult);
    setStatus("success");
    setShowManualPicker(false);
  };

  const getDisposalBadgeColor = (type: string) => {
    switch (type.toLowerCase()) {
      case "recyclable":
        return { text: "#166534", bg: "#E8F8EE", border: "#C7E7D2" };
      case "organic":
        return { text: "#0F766E", bg: "#E6F4F1", border: "#BBE5DE" };
      case "e_waste":
        return { text: "#D97706", bg: "#FEF3C7", border: "#FDE68A" };
      case "hazardous":
        return { text: "#DC2626", bg: "#FEE2E2", border: "#FECACA" };
      case "sanitary":
        return { text: "#D97706", bg: "#FEF3C7", border: "#FDE68A" };
      default:
        return { text: "#647067", bg: "#F1F5F2", border: "#E2ECE6" };
    }
  };

  return (
    <div className="max-w-2xl mx-auto space-y-6 pb-12 animate-in fade-in duration-300">
      {/* Hidden File Input */}
      <input
        type="file"
        ref={fileInputRef}
        onChange={handleFileChange}
        accept="image/*"
        className="hidden"
      />

      {/* Top Header */}
      <div className="flex items-center gap-3 pt-2">
        <button
          onClick={onBack}
          id="btn-classify-back"
          className="w-10 h-10 rounded-full bg-white border border-[#E2ECE6] text-[#17211B] flex items-center justify-center hover:bg-[#F7F9F7] transition-colors shadow-sm"
          title="Back"
        >
          <ArrowLeft className="w-5 h-5" />
        </button>
        <div>
          <h1 className="text-2xl font-bold tracking-tight text-[#17211B]">
            Classify Waste
          </h1>
          <p className="text-xs text-[#647067]">
            Take a photo or upload an image to identify the waste and find the right disposal method.
          </p>
        </div>
      </div>

      {/* Main Interactive Stage */}
      {status === "idle" && (
        <div className="bg-white rounded-[20px] p-6 border border-[#D9EADB] shadow-sm space-y-5">
          <div
            onClick={() => fileInputRef.current?.click()}
            className="w-full h-44 rounded-2xl bg-[#EAF5EE] border-2 border-dashed border-[#CCE4D3] hover:border-[#166534] flex flex-col items-center justify-center gap-3 cursor-pointer transition-all hover:bg-[#e4f1e8] group"
          >
            <div className="w-12 h-12 rounded-full bg-white flex items-center justify-center text-[#166534] shadow-sm group-hover:scale-105 transition-transform">
              <Camera className="w-6 h-6 text-[#166534]" />
            </div>
            <div className="text-center">
              <div className="text-sm font-bold text-[#17211B]">
                Take a photo or upload an image
              </div>
              <div className="text-xs text-[#647067] mt-0.5">
                Supports JPG, PNG, WEBP up to 20MB
              </div>
            </div>
          </div>

          <div className="flex flex-col sm:flex-row gap-3">
            <button
              onClick={() => fileInputRef.current?.click()}
              id="btn-take-photo"
              className="flex-1 py-3 px-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
            >
              <Camera className="w-4 h-4" />
              Take Photo
            </button>
            <button
              onClick={() => fileInputRef.current?.click()}
              id="btn-upload-image"
              className="flex-1 py-3 px-4 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <Upload className="w-4 h-4 text-[#647067]" />
              Upload Image
            </button>
          </div>
        </div>
      )}

      {/* Selected Image Preview State */}
      {status === "selected" && selectedImage && (
        <div className="bg-white rounded-[20px] p-5 border border-[#D9EADB] shadow-sm space-y-4">
          <div className="relative w-full aspect-4/3 rounded-2xl bg-[#E9F3EC] overflow-hidden">
            <img
              src={selectedImage}
              alt="Selected waste preview"
              className="w-full h-full object-cover"
            />
            <button
              onClick={handleReset}
              className="absolute top-3 right-3 w-9 h-9 rounded-full bg-black/60 hover:bg-black/80 text-white flex items-center justify-center transition-colors"
              title="Remove image"
            >
              <X className="w-5 h-5" />
            </button>
          </div>

          <div className="flex items-center gap-2 px-1 text-xs font-semibold text-[#166534]">
            <span className="w-2 h-2 rounded-full bg-[#166534]" />
            Image ready to analyze
          </div>

          <div className="flex gap-3 pt-1">
            <button
              onClick={() => fileInputRef.current?.click()}
              className="flex-1 py-3 px-4 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              <RefreshCw className="w-4 h-4 text-[#647067]" />
              Retake
            </button>
            <button
              onClick={handleClassify}
              id="btn-classify-submit"
              className="flex-1 py-3 px-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
            >
              <Sparkles className="w-4 h-4" />
              Classify
            </button>
          </div>
        </div>
      )}

      {/* Analyzing Progress State */}
      {status === "analyzing" && (
        <div className="bg-white rounded-[20px] p-10 border border-[#D9EADB] shadow-sm text-center space-y-4">
          <div className="w-14 h-14 rounded-full bg-[#E8F8EE] flex items-center justify-center text-[#166534] mx-auto animate-spin">
            <RefreshCw className="w-7 h-7" />
          </div>
          <div className="space-y-1">
            <div className="text-lg font-bold text-[#17211B]">
              Analyzing your waste...
            </div>
            <div className="text-sm font-semibold text-[#166534]">
              {analysisStep}
            </div>
          </div>
        </div>
      )}

      {/* Classification Success Result State */}
      {status === "success" && result && (
        <div className="bg-white rounded-[20px] p-6 border border-[#D9EADB] shadow-sm space-y-5">
          {result.category !== "unknown" ? (
            <>
              {/* Header */}
              <div className="flex items-center gap-2 text-sm font-bold text-[#166534]">
                <CheckCircle2 className="w-5 h-5 text-[#166534]" />
                <span>Classification Complete</span>
              </div>

              {/* Image Preview */}
              {selectedImage && (
                <div className="w-full h-48 rounded-2xl bg-[#E9F3EC] overflow-hidden">
                  <img
                    src={selectedImage}
                    alt={result.item}
                    className="w-full h-full object-cover"
                  />
                </div>
              )}

              {/* Item Name & Category Badge */}
              <div className="flex items-start justify-between gap-3">
                <div>
                  <h2 className="text-2xl font-bold text-[#17211B]">
                    {result.item}
                  </h2>
                  <p className="text-xs text-[#647067] capitalize mt-0.5">
                    Category: {result.category.replace("_", " ")}
                  </p>
                </div>

                {(() => {
                  const badge = getDisposalBadgeColor(result.disposalType);
                  return (
                    <span
                      style={{ color: badge.text, backgroundColor: badge.bg, borderColor: badge.border }}
                      className="px-3 py-1 rounded-xl text-xs font-bold border capitalize"
                    >
                      {result.disposalType}
                    </span>
                  );
                })()}
              </div>

              {/* Confidence Bar */}
              {result.confidence != null && result.confidence > 0 && (
                <div className="space-y-1.5">
                  <div className="flex justify-between text-xs font-medium text-[#647067]">
                    <span>AI Confidence</span>
                    <span className="font-bold text-[#17211B]">{Math.round(result.confidence * 100)}%</span>
                  </div>
                  <div className="w-full h-2 bg-[#E2ECE6] rounded-full overflow-hidden">
                    <div
                      className="h-full bg-[#166534] rounded-full transition-all duration-500"
                      style={{ width: `${Math.round(result.confidence * 100)}%` }}
                    />
                  </div>
                </div>
              )}

              {/* Disposal Recommendation Card */}
              {(() => {
                const badge = getDisposalBadgeColor(result.disposalType);
                return (
                  <div
                    style={{ backgroundColor: badge.bg, borderColor: badge.border }}
                    className="p-4 rounded-2xl border space-y-2"
                  >
                    <div className="flex items-center gap-2.5">
                      <div className="w-8 h-8 rounded-full bg-white flex items-center justify-center shadow-xs">
                        <Recycle className="w-4 h-4" style={{ color: badge.text }} />
                      </div>
                      <div>
                        <div className="text-[11px] font-bold text-[#647067] uppercase tracking-wider">
                          Recommended Disposal
                        </div>
                        <div className="text-sm font-bold capitalize" style={{ color: badge.text }}>
                          {result.disposalType} Stream
                        </div>
                      </div>
                    </div>
                    <p className="text-xs text-[#17211B] leading-relaxed">
                      {result.disposalInstruction}
                    </p>
                  </div>
                );
              })()}

              {/* Actions */}
              <div className="space-y-2.5 pt-1">
                <button
                  onClick={() => onNavigateToExplore && onNavigateToExplore(result.category)}
                  id="btn-find-collection-point"
                  className="w-full py-3.5 px-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
                >
                  <MapPin className="w-4 h-4" />
                  Find Collection Point
                </button>

                <button
                  onClick={handleReset}
                  id="btn-classify-another"
                  className="w-full py-3.5 px-4 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-colors cursor-pointer"
                >
                  <RefreshCw className="w-4 h-4 text-[#647067]" />
                  Classify Another
                </button>
              </div>
            </>
          ) : (
            // Unknown Identification State
            <div className="text-center space-y-4 py-4">
              <div className="w-14 h-14 rounded-full bg-[#FEF3C7] text-[#D97706] flex items-center justify-center mx-auto">
                <HelpCircle className="w-7 h-7" />
              </div>
              <div className="space-y-1">
                <h2 className="text-lg font-bold text-[#17211B]">
                  We couldn't confidently identify this item.
                </h2>
                <p className="text-xs text-[#647067] max-w-sm mx-auto">
                  Try taking a clearer photo with the entire item visible under good lighting.
                </p>
              </div>

              <div className="flex flex-col sm:flex-row gap-3 pt-2">
                <button
                  onClick={handleReset}
                  className="flex-1 py-3 px-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
                >
                  <RefreshCw className="w-4 h-4" />
                  Try Again
                </button>
                <button
                  onClick={() => setShowManualPicker(true)}
                  className="flex-1 py-3 px-4 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-colors cursor-pointer"
                >
                  <FileText className="w-4 h-4 text-[#647067]" />
                  Choose Manually
                </button>
              </div>
            </div>
          )}
        </div>
      )}

      {/* Error State */}
      {status === "error" && (
        <div className="bg-white rounded-[20px] p-6 border border-[#FEE2E2] shadow-sm text-center space-y-4">
          <div className="w-14 h-14 rounded-full bg-[#FEE2E2] text-[#DC2626] flex items-center justify-center mx-auto">
            <AlertCircle className="w-7 h-7" />
          </div>
          <div className="space-y-1">
            <div className="text-lg font-bold text-[#17211B]">
              Classification Error
            </div>
            <p className="text-xs text-[#647067] max-w-sm mx-auto">
              {errorMessage}
            </p>
          </div>

          <div className="flex gap-3 pt-2 max-w-md mx-auto">
            <button
              onClick={handleClassify}
              className="flex-1 py-3 px-4 rounded-2xl bg-[#166534] hover:bg-[#145a2f] text-white font-bold text-sm flex items-center justify-center gap-2 shadow-sm transition-colors cursor-pointer"
            >
              <RefreshCw className="w-4 h-4" />
              Try Again
            </button>
            <button
              onClick={() => setOfflineSaved(true)}
              className="flex-1 py-3 px-4 rounded-2xl bg-white border border-[#D9EADB] hover:bg-[#F7F9F7] text-[#17211B] font-semibold text-sm flex items-center justify-center gap-2 transition-colors cursor-pointer"
            >
              {offlineSaved ? (
                <>
                  <CheckCircle2 className="w-4 h-4 text-[#166534]" />
                  Saved Locally
                </>
              ) : (
                <>
                  <FileText className="w-4 h-4 text-[#647067]" />
                  Save Image
                </>
              )}
            </button>
          </div>
        </div>
      )}

      {/* Manual Category Picker Modal */}
      {showManualPicker && (
        <div className="fixed inset-0 z-50 bg-black/50 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="bg-white rounded-[24px] max-w-md w-full p-6 space-y-4 shadow-xl max-h-[85vh] flex flex-col">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="text-lg font-bold text-[#17211B]">
                  Select Category Manually
                </h3>
                <p className="text-xs text-[#647067]">
                  Choose the matching waste type for your item
                </p>
              </div>
              <button
                onClick={() => setShowManualPicker(false)}
                className="w-8 h-8 rounded-full bg-[#F7F9F7] text-[#647067] flex items-center justify-center hover:text-[#17211B]"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="overflow-y-auto space-y-2.5 flex-1 pr-1">
              {CATEGORY_OPTIONS.map((opt) => (
                <button
                  key={opt.category}
                  onClick={() => handleSelectManual(opt.category, opt.label)}
                  className="w-full p-3 rounded-2xl bg-[#F7F9F7] hover:bg-[#EAF5EE] border border-[#E2ECE6] text-left flex items-center gap-3 transition-colors cursor-pointer group"
                >
                  <div
                    style={{ backgroundColor: opt.bg, color: opt.color }}
                    className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
                  >
                    <opt.icon className="w-5 h-5" />
                  </div>
                  <div className="flex-1">
                    <div className="text-sm font-bold text-[#17211B] group-hover:text-[#166534]">
                      {opt.label}
                    </div>
                    <div className="text-xs text-[#647067]">{opt.example}</div>
                  </div>
                  <ChevronRight className="w-4 h-4 text-[#647067] group-hover:text-[#166534]" />
                </button>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Recent Classifications Section */}
      <div className="space-y-3 pt-2">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <Clock className="w-4 h-4 text-[#166534]" />
            <h2 className="text-lg font-semibold text-[#17211B]">
              Recent Classifications
            </h2>
          </div>
          {recentClassifications.length > 0 && (
            <span className="text-xs font-semibold text-[#647067]">
              {recentClassifications.length} items
            </span>
          )}
        </div>

        {recentClassifications.length === 0 ? (
          <div className="bg-white rounded-[18px] border border-[#D9EADB] p-6 text-center space-y-1">
            <p className="text-xs text-[#647067]">
              No previous waste classifications yet. Scan an item to start.
            </p>
          </div>
        ) : (
          <div className="bg-white rounded-[18px] border border-[#D9EADB] divide-y divide-[#E2ECE6] overflow-hidden shadow-sm">
            {recentClassifications.slice(0, 5).map((item, idx) => {
              const badge = getDisposalBadgeColor(item.disposalType);
              return (
                <div
                  key={item.id || idx}
                  onClick={() => {
                    setResult(item);
                    setStatus("success");
                  }}
                  className="p-3.5 flex items-center justify-between gap-3 hover:bg-[#F7F9F7] transition-colors cursor-pointer"
                >
                  <div className="flex items-center gap-3">
                    <div
                      style={{ backgroundColor: badge.bg, color: badge.text }}
                      className="w-10 h-10 rounded-xl flex items-center justify-center shrink-0"
                    >
                      <Recycle className="w-5 h-5" />
                    </div>
                    <div>
                      <div className="text-xs font-bold text-[#17211B]">
                        {item.item}
                      </div>
                      <div className="text-[11px] text-[#647067] capitalize">
                        {item.disposalType} · {item.createdAt ? new Date(item.createdAt).toLocaleDateString() : "Recent"}
                      </div>
                    </div>
                  </div>

                  <ChevronRight className="w-4 h-4 text-[#647067]" />
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};
