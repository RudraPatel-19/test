import React, { useState } from "react";
import { ChevronRight, Sparkles, MapPin, Award, CheckCircle2, Building2 } from "lucide-react";
import { CivicLoopLogo } from "../../components/CivicLoopLogo";

interface OnboardingScreenProps {
  onFinish: () => void;
}

interface OnboardingSlide {
  title: string;
  subtitle?: string;
  description: string;
  badge: string;
  icon: React.ReactNode;
}

export const OnboardingScreen: React.FC<OnboardingScreenProps> = ({ onFinish }) => {
  const [currentPage, setCurrentPage] = useState<number>(0);

  const slides: OnboardingSlide[] = [
    {
      title: "Welcome to CivicLoop",
      subtitle: "Cleaner cities. Smarter communities.",
      description:
        "CivicLoop connects citizens and communities to make waste reporting, collection, and recycling simpler.",
      badge: "Community Loop",
      icon: (
        <div className="relative flex items-center justify-center w-48 h-48 sm:w-56 sm:h-56 mx-auto">
          {/* Subtle Ambient Background Circles */}
          <div className="absolute inset-0 rounded-full bg-[#E8F5E9]/80 animate-pulse" />
          <div className="absolute inset-3 rounded-full bg-[#D8EEDC]/60" />
          
          {/* Official CivicLoop Logo Presentation */}
          <div className="relative z-10 p-4 bg-white rounded-3xl shadow-md border border-[#E2ECE6]">
            <CivicLoopLogo
              size={120}
              variant="emblem"
              showCitySilhouette={true}
              showRecycleBin={true}
              showLeaf={true}
              showBubbles={true}
            />
          </div>
        </div>
      )
    },
    {
      title: "Report. Track. Resolve.",
      description:
        "Report garbage and illegal dumping, share the location, and stay updated as your report moves toward resolution.",
      badge: "Real-time Verification",
      icon: (
        <div className="relative flex items-center justify-center w-48 h-48 sm:w-56 sm:h-56 mx-auto">
          <div className="absolute inset-0 rounded-full bg-[#E8F5E9]/80" />
          <div className="relative z-10 w-36 h-48 bg-white border-2 border-[#166534] rounded-2xl p-2 shadow-lg flex flex-col">
            {/* Phone Screen Map Area */}
            <div className="w-full h-28 bg-[#E2ECE6] rounded-lg relative overflow-hidden flex items-center justify-center">
              <div className="absolute inset-0 border border-[#B7E4C7] opacity-40 grid grid-cols-3 grid-rows-3" />
              {/* GPS Pin */}
              <div className="relative z-10 w-8 h-8 rounded-full bg-[#166534] text-white flex items-center justify-center shadow-md animate-bounce">
                <MapPin className="w-5 h-5 text-white" />
              </div>
            </div>
            {/* Status Ticket Item */}
            <div className="mt-2.5 flex items-center justify-between px-1.5 py-1 bg-[#F0FDF4] border border-[#DCFCE7] rounded-md">
              <div className="flex items-center space-x-1.5">
                <CheckCircle2 className="w-4 h-4 text-[#22C55E]" />
                <span className="text-[10px] font-bold text-[#166534]">Dispatch Active</span>
              </div>
              <span className="w-2 h-2 rounded-full bg-[#22C55E] animate-ping" />
            </div>
          </div>
        </div>
      )
    },
    {
      title: "Track Your Impact",
      description:
        "Earn Green Points, build better recycling habits, and see how your actions help create cleaner communities.",
      badge: "Eco Rewards",
      icon: (
        <div className="relative flex items-center justify-center w-48 h-48 sm:w-56 sm:h-56 mx-auto">
          <div className="absolute inset-0 rounded-full bg-[#E8F5E9]/80" />
          <div className="relative z-10 flex flex-col items-center">
            {/* Impact Circle */}
            <div className="w-32 h-32 rounded-full bg-gradient-to-tr from-[#166534] via-[#22C55E] to-[#0F766E] p-1 shadow-xl flex items-center justify-center">
              <div className="w-full h-full bg-white rounded-full flex flex-col items-center justify-center p-3 text-center">
                <Award className="w-8 h-8 text-[#166534] mb-1" />
                <span className="text-xs font-black tracking-tight text-[#166534]">GREEN POINTS</span>
                <span className="text-[10px] font-semibold text-[#0F766E]">Impact & Rewards</span>
              </div>
            </div>
            {/* Floating Sparkles & Badges */}
            <div className="flex items-center space-x-3 mt-3">
              <div className="px-2.5 py-1 rounded-full bg-[#FEF3C7] border border-[#FDE68A] text-[#92400E] text-[11px] font-bold shadow-sm flex items-center space-x-1">
                <Sparkles className="w-3 h-3 text-[#D97706]" />
                <span>Leaderboard</span>
              </div>
              <div className="px-2.5 py-1 rounded-full bg-[#DCFCE7] border border-[#BBF7D0] text-[#166534] text-[11px] font-bold shadow-sm">
                Clean City
              </div>
            </div>
          </div>
        </div>
      )
    }
  ];

  const currentSlide = slides[currentPage];
  const isLastPage = currentPage === slides.length - 1;

  const handleNext = () => {
    if (isLastPage) {
      onFinish();
    } else {
      setCurrentPage((prev) => prev + 1);
    }
  };

  const handleSkip = () => {
    onFinish();
  };

  return (
    <div
      id="civicloop-onboarding-screen"
      className="fixed inset-0 z-50 flex flex-col justify-between bg-[#F7F9F7] text-[#17211B] p-6 sm:p-8 select-none overflow-y-auto"
      style={{ backgroundColor: "#F7F9F7" }}
      aria-label="CivicLoop Onboarding Flow"
    >
      {/* Top Bar: Skip Button */}
      <div className="w-full flex items-center justify-between max-w-md mx-auto">
        <div className="text-xs font-bold uppercase tracking-widest text-[#166534]/70">
          CivicLoop
        </div>
        <button
          id="btn-onboarding-skip"
          onClick={handleSkip}
          className="text-sm font-semibold text-[#166534] hover:text-[#22C55E] px-3 py-1.5 rounded-lg transition-colors cursor-pointer"
        >
          {isLastPage ? "" : "Skip"}
        </button>
      </div>

      {/* Center Swipable Content */}
      <div className="flex-1 flex flex-col items-center justify-center max-w-md mx-auto w-full text-center py-6">
        {/* Visual Illustration */}
        <div className="mb-6 transform transition-all duration-300">
          {currentSlide.icon}
        </div>

        {/* Badge */}
        <div className="mb-3 inline-flex items-center px-3 py-1 rounded-full bg-[#E8F5E9] text-[#166534] text-xs font-bold tracking-wide">
          {currentSlide.badge}
        </div>

        {/* Title */}
        <h2 className="text-2xl sm:text-3xl font-extrabold text-[#17211B] tracking-tight leading-tight mb-2">
          {currentSlide.title}
        </h2>

        {/* Optional Subtitle */}
        {currentSlide.subtitle && (
          <p className="text-sm font-semibold text-[#166534] mb-3">
            {currentSlide.subtitle}
          </p>
        )}

        {/* Description */}
        <p className="text-sm sm:text-base text-[#647067] leading-relaxed max-w-xs sm:max-w-sm px-2">
          {currentSlide.description}
        </p>
      </div>

      {/* Bottom Area: Indicators & Navigation Button */}
      <div className="w-full max-w-md mx-auto flex flex-col items-center space-y-6 pb-2">
        {/* Step Indicators */}
        <div className="flex items-center space-x-2">
          {slides.map((_, idx) => (
            <button
              key={idx}
              onClick={() => setCurrentPage(idx)}
              className={`h-2 transition-all duration-300 rounded-full cursor-pointer ${
                idx === currentPage
                  ? "w-6 bg-[#166534]"
                  : "w-2 bg-[#D1DDD5] hover:bg-[#A3B3A8]"
              }`}
              aria-label={`Go to slide ${idx + 1}`}
            />
          ))}
        </div>

        {/* Primary Action Button */}
        <button
          id="btn-onboarding-next"
          onClick={handleNext}
          className="w-full h-14 bg-[#166534] hover:bg-[#1B4332] active:scale-[0.99] text-white font-bold text-base rounded-2xl flex items-center justify-center space-x-2 shadow-sm transition-all duration-150 cursor-pointer"
        >
          <span>{isLastPage ? "Get Started" : "Next"}</span>
          <ChevronRight className="w-5 h-5 ml-1" />
        </button>
      </div>
    </div>
  );
};
