import React from "react";

interface CivicLoopLogoProps {
  size?: number;
  className?: string;
  variant?: "emblem" | "full" | "horizontal" | "compact";
  showCitySilhouette?: boolean;
  showRecycleBin?: boolean;
  showLeaf?: boolean;
  showBubbles?: boolean;
  showTagline?: boolean;
  animated?: boolean;
}

export const CivicLoopLogo: React.FC<CivicLoopLogoProps> = ({
  size = 120,
  className = "",
  variant = "emblem",
  showCitySilhouette = true,
  showRecycleBin = true,
  showLeaf = true,
  showBubbles = true,
  showTagline = true,
  animated = false,
}) => {
  // Pure emblem SVG
  const renderEmblem = (emblemSize: number) => (
    <svg
      width={emblemSize}
      height={emblemSize}
      viewBox="0 0 240 200"
      fill="none"
      xmlns="http://www.w3.org/2000/svg"
      className={`relative z-10 transition-transform ${animated ? "animate-pulse" : ""}`}
      role="img"
      aria-label="CivicLoop Infinity Emblem with Leaf, Recycle Bin and Cityscape"
    >
      <defs>
        {/* Deep Forest to Vibrant Emerald Gradient for Left Loop */}
        <linearGradient id="leftLoopGrad" x1="20" y1="140" x2="130" y2="40" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#0B301E" />
          <stop offset="45%" stopColor="#145A32" />
          <stop offset="85%" stopColor="#22C55E" />
          <stop offset="100%" stopColor="#4ADE80" />
        </linearGradient>

        {/* Top Arch Gradient */}
        <linearGradient id="topArchGrad" x1="60" y1="10" x2="160" y2="40" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#166534" />
          <stop offset="50%" stopColor="#22C55E" />
          <stop offset="100%" stopColor="#86EFAC" />
        </linearGradient>

        {/* Right Loop to Leaf Gradient */}
        <linearGradient id="rightLoopGrad" x1="110" y1="100" x2="200" y2="150" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#15803D" />
          <stop offset="50%" stopColor="#22C55E" />
          <stop offset="100%" stopColor="#16A34A" />
        </linearGradient>

        {/* Leaf Gradient */}
        <linearGradient id="leafGrad" x1="160" y1="70" x2="220" y2="20" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#22C55E" />
          <stop offset="60%" stopColor="#4ADE80" />
          <stop offset="100%" stopColor="#86EFAC" />
        </linearGradient>

        {/* Recycle Bin Gradient */}
        <linearGradient id="binGrad" x1="160" y1="95" x2="185" y2="135" gradientUnits="userSpaceOnUse">
          <stop offset="0%" stopColor="#15803D" />
          <stop offset="100%" stopColor="#22C55E" />
        </linearGradient>

        {/* Ambient Drop Shadow */}
        <filter id="loopGlow" x="-10%" y="-10%" width="120%" height="120%" filterUnits="userSpaceOnUse">
          <feDropShadow dx="0" dy="4" stdDeviation="5" floodColor="#0F3823" floodOpacity="0.15" />
        </filter>
      </defs>

      {/* 1. Subtle City Skyline Silhouette in the Loop Center Backdrop */}
      {showCitySilhouette && (
        <g opacity="0.22" transform="translate(45, 68) scale(0.65)">
          {/* Skyline buildings */}
          <rect x="20" y="40" width="16" height="40" rx="1" fill="#0F766E" />
          <rect x="40" y="20" width="22" height="60" rx="1.5" fill="#0F766E" />
          {/* Spire */}
          <polygon points="51,5 49,20 53,20" fill="#0F766E" />
          <rect x="66" y="32" width="18" height="48" rx="1" fill="#0F766E" />
          <rect x="88" y="15" width="24" height="65" rx="1.5" fill="#0F766E" />
          <polygon points="100,0 98,15 102,15" fill="#0F766E" />
          <rect x="116" y="36" width="16" height="44" rx="1" fill="#0F766E" />
          <rect x="136" y="25" width="20" height="55" rx="1.5" fill="#0F766E" />
        </g>
      )}

      {/* 2. Floating Ecological Particles / Water Droplets (Top Left) */}
      {showBubbles && (
        <g id="eco-bubbles">
          <circle cx="58" cy="46" r="3.5" fill="#4ADE80" opacity="0.85" />
          <circle cx="48" cy="56" r="4.5" fill="#22C55E" opacity="0.9" />
          <circle cx="68" cy="32" r="2.5" fill="#86EFAC" opacity="0.8" />
        </g>
      )}

      {/* 3. The Top Arch Ribbon Swooping Down */}
      <path
        d="M 62 60 C 72 32 110 20 152 28 C 160 30 166 32 172 36 C 165 44 152 46 142 44 C 114 38 88 46 78 66 Z"
        fill="url(#topArchGrad)"
        filter="url(#loopGlow)"
      />

      {/* 4. The Infinity Figure-8 Main Loops */}
      {/* Left Deep Green Loop */}
      <path
        d="M 120 102 C 104 84 85 75 62 75 C 32 75 14 96 14 122 C 14 148 34 168 64 168 C 92 168 114 150 134 128 L 152 108 C 168 90 185 82 204 84 C 200 70 182 66 166 74 C 148 82 134 94 120 102 Z"
        fill="url(#leftLoopGrad)"
        filter="url(#loopGlow)"
      />

      {/* Left Loop Hollow Center for True Infinity Ring Structure */}
      <path
        d="M 63 94 C 47 94 34 106 34 122 C 34 138 47 149 63 149 C 78 149 92 138 104 123 C 92 106 79 94 63 94 Z"
        fill="#FFFFFF"
      />

      {/* Right Emerald Loop & Upward Swoop */}
      <path
        d="M 120 102 C 136 120 156 140 182 140 C 206 140 226 120 226 95 C 226 80 216 66 200 62 C 202 74 198 84 190 92 C 182 100 170 106 156 108 L 138 110 C 131 106 125 103 120 102 Z"
        fill="url(#rightLoopGrad)"
      />

      {/* Right Loop Outer Sweep to Leaf Base */}
      <path
        d="M 182 140 C 158 140 140 124 124 106 C 138 92 154 82 174 80 C 196 78 214 90 214 108 C 214 126 200 140 182 140 Z"
        fill="none"
        stroke="url(#rightLoopGrad)"
        strokeWidth="14"
        strokeLinecap="round"
      />

      {/* 5. The Sprouting Eco Leaf on Upper Right */}
      {showLeaf && (
        <g id="eco-sprout" filter="url(#loopGlow)">
          {/* Leaf Stem */}
          <path
            d="M 172 82 Q 186 64 206 48"
            stroke="#15803D"
            strokeWidth="3"
            strokeLinecap="round"
            fill="none"
          />
          {/* Leaf Blade */}
          <path
            d="M 184 62 C 182 40 205 24 226 22 C 228 42 214 62 192 68 C 187 69 184 66 184 62 Z"
            fill="url(#leafGrad)"
          />
          {/* Leaf Center Vein */}
          <path
            d="M 187 64 Q 204 46 220 28"
            stroke="#FFFFFF"
            strokeWidth="1.5"
            strokeLinecap="round"
            strokeOpacity="0.8"
          />
        </g>
      )}

      {/* 6. Recycling Bin in Right Loop Center */}
      {showRecycleBin && (
        <g id="recycle-bin" transform="translate(170, 96) scale(0.82)">
          {/* Bin Container Body */}
          <path
            d="M 4 10 L 8 36 C 8.5 38 10.5 40 13 40 L 25 40 C 27.5 40 29.5 38 30 36 L 34 10 Z"
            fill="url(#binGrad)"
          />
          {/* Bin Lid */}
          <rect x="2" y="5" width="34" height="4" rx="2" fill="#0F766E" />
          <rect x="13" y="2" width="12" height="3.5" rx="1.5" fill="#0F766E" />

          {/* White Recycle Arrows Symbol */}
          <g transform="translate(11, 16) scale(0.65)" stroke="#FFFFFF" strokeWidth="2.2" fill="none" strokeLinecap="round" strokeLinejoin="round">
            {/* Top Arrow */}
            <path d="M 5 2 L 15 2 L 18 7" />
            <polyline points="12, -1 16, 2 12, 5" fill="#FFFFFF" />
            {/* Right Bottom Arrow */}
            <path d="M 21 10 L 15 20 L 10 20" />
            <polyline points="13, 23 9, 20 13, 17" fill="#FFFFFF" />
            {/* Left Up Arrow */}
            <path d="M 5 18 L 1 10 L 6 5" />
            <polyline points="3, 5 7, 5 6, 9" fill="#FFFFFF" />
          </g>
        </g>
      )}
    </svg>
  );

  // Variant: Emblem only
  if (variant === "emblem") {
    return (
      <div
        className={`inline-flex items-center justify-center ${className}`}
        style={{ width: size, height: (size * 200) / 240 }}
      >
        {renderEmblem(size)}
      </div>
    );
  }

  // Variant: Compact Horizontal (for Navbar & headers)
  if (variant === "horizontal" || variant === "compact") {
    return (
      <div className={`inline-flex items-center gap-3 select-none ${className}`}>
        <div className="shrink-0" style={{ width: size, height: (size * 200) / 240 }}>
          {renderEmblem(size)}
        </div>
        <div className="flex flex-col justify-center">
          <div className="flex items-baseline tracking-tight font-extrabold text-[#0D3823] leading-none">
            <span style={{ fontSize: size * 0.44 }} className="text-[#0D3823] font-bold">
              Civic
            </span>
            <span style={{ fontSize: size * 0.44 }} className="text-[#22C55E] font-bold">
              Loop
            </span>
          </div>
          {showTagline && (
            <span
              style={{ fontSize: Math.max(10, size * 0.16) }}
              className="text-[#5A6B60] font-medium tracking-tight mt-0.5"
            >
              Cleaner cities. Smarter communities.
            </span>
          )}
        </div>
      </div>
    );
  }

  // Variant: Full Vertical (Matches Splash & Presentation screen)
  return (
    <div className={`flex flex-col items-center text-center select-none ${className}`}>
      {/* Emblem */}
      <div style={{ width: size, height: (size * 200) / 240 }} className="mb-3">
        {renderEmblem(size)}
      </div>

      {/* Wordmark */}
      <div className="flex items-center justify-center font-extrabold tracking-tight leading-none mb-2">
        <span style={{ fontSize: size * 0.32 }} className="text-[#0D3823]">
          Civic
        </span>
        <span style={{ fontSize: size * 0.32 }} className="text-[#22C55E]">
          Loop
        </span>
      </div>

      {/* Horizontal Brand Line */}
      <div className="w-16 h-1 rounded-full bg-[#E2ECE6] overflow-hidden mb-2.5">
        <div className="w-1/2 h-full bg-[#22C55E] rounded-full" />
      </div>

      {/* Tagline */}
      {showTagline && (
        <p
          style={{ fontSize: Math.max(12, size * 0.13) }}
          className="font-medium text-[#5A6B60] tracking-tight max-w-xs"
        >
          Cleaner cities. Smarter communities.
        </p>
      )}
    </div>
  );
};
