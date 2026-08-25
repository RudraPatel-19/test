import React, { useEffect, useState } from "react";
import { CivicLoopLogo } from "../../components/CivicLoopLogo";

interface SplashScreenProps {
  onFinish?: () => void;
  durationMs?: number;
}

export const SplashScreen: React.FC<SplashScreenProps> = ({
  onFinish,
  durationMs = 2400
}) => {
  // Phase animation stages
  const [logoVisible, setLogoVisible] = useState(false);
  const [titleVisible, setTitleVisible] = useState(false);
  const [spinnerVisible, setSpinnerVisible] = useState(false);
  const [isExiting, setIsExiting] = useState(false);

  useEffect(() => {
    // 50ms: Fade in logo and emblem
    const t1 = setTimeout(() => {
      setLogoVisible(true);
    }, 50);

    // 350ms: Fade in title & tagline
    const t2 = setTimeout(() => {
      setTitleVisible(true);
    }, 350);

    // 600ms: Show loading spinner
    const t3 = setTimeout(() => {
      setSpinnerVisible(true);
    }, 600);

    // Fade-out exit transition before completing
    const tExit = setTimeout(() => {
      setIsExiting(true);
    }, durationMs - 350);

    // Finish
    const tFinish = setTimeout(() => {
      if (onFinish) {
        onFinish();
      }
    }, durationMs);

    return () => {
      clearTimeout(t1);
      clearTimeout(t2);
      clearTimeout(t3);
      clearTimeout(tExit);
      clearTimeout(tFinish);
    };
  }, [onFinish, durationMs]);

  return (
    <div
      id="civicloop-splash-screen"
      className={`fixed inset-0 z-50 flex flex-col justify-between bg-white text-[#17211B] select-none transition-opacity duration-300 overflow-hidden ${
        isExiting ? "opacity-0 pointer-events-none" : "opacity-100"
      }`}
      aria-label="CivicLoop Splash Screen"
    >
      {/* Top Status Bar Placeholder Area */}
      <div className="w-full pt-4 px-6 flex justify-between items-center text-xs font-semibold text-[#1B4332]/60 select-none">
        <span>9:41</span>
        <div className="flex items-center gap-1.5">
          <div className="flex gap-0.5 items-end h-3">
            <div className="w-0.5 h-1 bg-[#1B4332]/60 rounded-full" />
            <div className="w-0.5 h-1.5 bg-[#1B4332]/60 rounded-full" />
            <div className="w-0.5 h-2.5 bg-[#1B4332]/60 rounded-full" />
            <div className="w-0.5 h-3 bg-[#1B4332]/60 rounded-full" />
          </div>
          <div className="w-4 h-2.5 border border-[#1B4332]/60 rounded-sm p-0.5 flex items-center">
            <div className="w-full h-full bg-[#1B4332]/60 rounded-xs" />
          </div>
        </div>
      </div>

      {/* Main Center Content (Exact Replica of User's Uploaded Splash Screen) */}
      <div className="flex-1 flex flex-col items-center justify-center px-6 -mt-8">
        {/* CivicLoop Logo Emblem */}
        <div
          className="transition-all ease-out duration-700 transform"
          style={{
            opacity: logoVisible ? 1 : 0,
            transform: logoVisible ? "scale(1.0)" : "scale(0.92)",
            transitionTimingFunction: "cubic-bezier(0.16, 1, 0.3, 1)"
          }}
        >
          <CivicLoopLogo
            size={180}
            variant="emblem"
            showCitySilhouette={true}
            showRecycleBin={true}
            showLeaf={true}
            showBubbles={true}
          />
        </div>

        {/* Wordmark and Tagline */}
        <div
          className="flex flex-col items-center mt-3 text-center transition-all duration-700 transform"
          style={{
            opacity: titleVisible ? 1 : 0,
            transform: titleVisible ? "translateY(0)" : "translateY(10px)"
          }}
        >
          <div className="flex items-baseline tracking-tight font-extrabold text-4xl sm:text-5xl">
            <span className="text-[#0D3823] font-bold">Civic</span>
            <span className="text-[#22C55E] font-bold">Loop</span>
          </div>

          {/* Accent Pill Bar */}
          <div className="w-20 h-1 rounded-full bg-[#E2ECE6] overflow-hidden my-3.5 flex">
            <div className="w-1/2 h-full bg-[#22C55E] rounded-full" />
          </div>

          <p className="text-[#5A6B60] text-sm sm:text-base font-normal tracking-tight">
            Cleaner cities. Smarter communities.
          </p>
        </div>

        {/* Circular Loading Spinner Arc */}
        <div
          className="mt-12 transition-opacity duration-500"
          style={{ opacity: spinnerVisible ? 1 : 0 }}
        >
          <svg
            className="animate-spin w-8 h-8 text-[#22C55E]"
            xmlns="http://www.w3.org/2000/svg"
            fill="none"
            viewBox="0 0 24 24"
          >
            <circle
              className="opacity-20"
              cx="12"
              cy="12"
              r="10"
              stroke="#22C55E"
              strokeWidth="3.5"
            />
            <path
              className="opacity-90"
              fill="currentColor"
              d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"
            />
          </svg>
        </div>
      </div>

      {/* Illustrated City & Landscape Footer (Matching the artwork at the bottom of the uploaded logo) */}
      <div className="relative w-full h-44 sm:h-52 overflow-hidden pointer-events-none select-none">
        <svg
          viewBox="0 0 400 160"
          preserveAspectRatio="none"
          className="absolute bottom-0 left-0 w-full h-full"
          fill="none"
          xmlns="http://www.w3.org/2000/svg"
        >
          <defs>
            <linearGradient id="skyGrad" x1="200" y1="0" x2="200" y2="160" gradientUnits="userSpaceOnUse">
              <stop offset="0%" stopColor="#FFFFFF" stopOpacity="0" />
              <stop offset="100%" stopColor="#EBF4EE" stopOpacity="0.8" />
            </linearGradient>

            <linearGradient id="hillGrad1" x1="0" y1="120" x2="400" y2="160" gradientUnits="userSpaceOnUse">
              <stop offset="0%" stopColor="#E2F0E7" />
              <stop offset="100%" stopColor="#D4EAD9" />
            </linearGradient>

            <linearGradient id="hillGrad2" x1="0" y1="130" x2="400" y2="160" gradientUnits="userSpaceOnUse">
              <stop offset="0%" stopColor="#C9E6D1" />
              <stop offset="100%" stopColor="#BCE0C6" />
            </linearGradient>

            <linearGradient id="treeGrad" x1="0" y1="0" x2="0" y2="1" gradientUnits="userSpaceOnUse">
              <stop offset="0%" stopColor="#A8DAB5" />
              <stop offset="100%" stopColor="#8CCB9D" />
            </linearGradient>
          </defs>

          {/* Background Sky Mist */}
          <rect x="0" y="0" width="400" height="160" fill="url(#skyGrad)" />

          {/* Flying Birds in Distance */}
          <g stroke="#9BB5A4" strokeWidth="1.2" strokeLinecap="round" opacity="0.6">
            <path d="M 95 38 Q 100 35 105 38 Q 110 35 115 38" fill="none" />
            <path d="M 280 34 Q 285 31 290 34 Q 295 31 300 34" fill="none" />
          </g>

          {/* Distant Skyscrapers in Soft Fog */}
          <g fill="#D8E8DD" opacity="0.65">
            <rect x="115" y="45" width="22" height="75" rx="1" />
            <rect x="142" y="58" width="18" height="62" rx="1" />
            <rect x="165" y="66" width="16" height="54" rx="1" />
            <rect x="186" y="50" width="20" height="70" rx="1" />
            <rect x="210" y="32" width="28" height="88" rx="1.5" />
            <polygon points="224,18 222,32 226,32" fill="#C5DDD0" />
            <rect x="244" y="60" width="20" height="60" rx="1" />
            <rect x="270" y="48" width="24" height="72" rx="1" />
          </g>

          {/* Foreground Modern Buildings */}
          <g fill="#CDE3D5" opacity="0.8">
            <rect x="110" y="70" width="24" height="60" rx="1.5" />
            <rect x="178" y="75" width="24" height="55" rx="1.5" />
            {/* Windows grid lines */}
            <line x1="184" y1="82" x2="196" y2="82" stroke="#FFFFFF" strokeWidth="1" strokeOpacity="0.6" />
            <line x1="184" y1="88" x2="196" y2="88" stroke="#FFFFFF" strokeWidth="1" strokeOpacity="0.6" />
            <line x1="184" y1="94" x2="196" y2="94" stroke="#FFFFFF" strokeWidth="1" strokeOpacity="0.6" />
            <rect x="220" y="65" width="26" height="65" rx="1.5" />
          </g>

          {/* Layer 1 Rolling Green Hill */}
          <path
            d="M -20 140 Q 80 110 200 125 T 420 130 L 420 160 L -20 160 Z"
            fill="url(#hillGrad1)"
          />

          {/* Layer 2 Rolling Green Hill */}
          <path
            d="M -20 148 Q 120 135 240 142 T 420 138 L 420 160 L -20 160 Z"
            fill="url(#hillGrad2)"
          />

          {/* Road / Clean Pathway curving into city */}
          <path
            d="M 120 160 C 140 148 180 142 210 138 L 220 138 C 190 144 160 152 145 160 Z"
            fill="#FFFFFF"
            opacity="0.85"
          />

          {/* Left Trees Cluster */}
          <g id="trees-left">
            {/* Tree 1 */}
            <circle cx="28" cy="138" r="14" fill="#C2E6CC" />
            <line x1="28" y1="138" x2="28" y2="152" stroke="#7BA887" strokeWidth="2" />
            <line x1="28" y1="144" x2="33" y2="140" stroke="#7BA887" strokeWidth="1.5" />
            <line x1="28" y1="147" x2="24" y2="143" stroke="#7BA887" strokeWidth="1.5" />

            {/* Tree 2 */}
            <circle cx="52" cy="134" r="17" fill="#B3DFBE" />
            <line x1="52" y1="134" x2="52" y2="154" stroke="#6F9D7C" strokeWidth="2.2" />
            <line x1="52" y1="140" x2="58" y2="135" stroke="#6F9D7C" strokeWidth="1.5" />
            <line x1="52" y1="145" x2="47" y2="140" stroke="#6F9D7C" strokeWidth="1.5" />

            {/* Tree 3 */}
            <circle cx="76" cy="142" r="12" fill="#CCEBD4" />
            <line x1="76" y1="142" x2="76" y2="154" stroke="#7BA887" strokeWidth="1.8" />
          </g>

          {/* Midground Trees */}
          <circle cx="256" cy="140" r="13" fill="#BCE0C6" />
          <line x1="256" y1="140" x2="256" y2="154" stroke="#7BA887" strokeWidth="1.8" />

          {/* Right Trees Cluster */}
          <g id="trees-right">
            {/* Tree Big */}
            <circle cx="350" cy="130" r="22" fill="#A8DAB5" />
            <line x1="350" y1="130" x2="350" y2="156" stroke="#5E8F6C" strokeWidth="2.5" />
            <line x1="350" y1="138" x2="358" y2="132" stroke="#5E8F6C" strokeWidth="1.8" />
            <line x1="350" y1="144" x2="343" y2="138" stroke="#5E8F6C" strokeWidth="1.8" />

            {/* Tree Small Right */}
            <circle cx="384" cy="140" r="14" fill="#BFE4CB" />
            <line x1="384" y1="140" x2="384" y2="155" stroke="#7BA887" strokeWidth="2" />
          </g>
        </svg>
      </div>
    </div>
  );
};
