import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { Role } from "../../types";
import {
  Trophy,
  Award,
  Medal,
  Sparkles,
  TrendingUp,
  ShieldCheck,
  Coins,
  MapPin
} from "lucide-react";

export const LeaderboardView: React.FC = () => {
  const { users, currentUser } = useCivicLoop();
  const [selectedWard, setSelectedWard] = useState<string>("ALL");

  // Sort citizens by impact score
  const citizens = users
    .filter((u) => u.role === Role.CITIZEN)
    .sort((a, b) => b.impactScore - a.impactScore);

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Top Banner */}
      <div className="bg-gradient-to-br from-[#1B4332] via-[#2D6A4F] to-[#143225] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/30 relative overflow-hidden">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <span className="px-3 py-1 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC] border border-[#52B788]/40">
              Ward Eco-Champions
            </span>
            <h1 className="text-2xl md:text-3xl font-extrabold">Community Leaderboard</h1>
            <p className="text-[#D8F3DC] text-sm max-w-lg">
              Recognizing citizens and neighborhood groups actively closing the waste loop and restoring urban habitats.
            </p>
          </div>

          <div className="bg-[#142D21]/90 backdrop-blur-md p-5 rounded-2xl border border-[#52B788]/40 text-center">
            <p className="text-xs font-bold text-[#B7E4C7] uppercase">Your Standing</p>
            <div className="flex items-center justify-center gap-1.5 mt-1">
              <Trophy className="w-6 h-6 text-[#FBBF24]" />
              <span className="text-3xl font-black text-white">#3</span>
            </div>
            <p className="text-xs text-[#86EFAC] mt-0.5">{currentUser.impactScore} Impact Pts</p>
          </div>
        </div>
      </div>

      {/* Ward Monthly Waste Diversion Milestone */}
      <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-3">
        <div className="flex items-center justify-between">
          <div>
            <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-[#2D6A4F]" />
              Ward 04 Monthly Waste Diversion Goal
            </h3>
            <p className="text-xs text-[#52796F]">
              Community milestone: Divert 10,000 kg before end of month to unlock double credits!
            </p>
          </div>
          <span className="text-xs font-bold text-[#2D6A4F] bg-[#E8F5E9] px-2.5 py-1 rounded-lg">
            7,840 / 10,000 kg (78%)
          </span>
        </div>

        <div className="h-3 rounded-full bg-[#E2ECE6] overflow-hidden">
          <div
            className="h-full bg-gradient-to-r from-[#2D6A4F] to-[#52B788] rounded-full transition-all duration-500"
            style={{ width: "78%" }}
          />
        </div>
      </div>

      {/* Podium Top 3 */}
      <div className="grid grid-cols-3 gap-3 md:gap-6 items-end pt-4 pb-2">
        {/* Rank 2 (Silver) */}
        {citizens[1] && (
          <div className="bg-white rounded-2xl p-4 md:p-6 border border-[#E2ECE6] shadow-sm text-center space-y-2 flex flex-col items-center">
            <div className="w-12 h-12 md:w-16 md:h-16 rounded-full bg-slate-100 text-slate-700 flex items-center justify-center font-bold text-lg border-2 border-slate-300 shadow-sm relative">
              {citizens[1].name.charAt(0)}
              <div className="absolute -top-2 -right-1 w-6 h-6 rounded-full bg-slate-400 text-white text-xs font-bold flex items-center justify-center">
                2
              </div>
            </div>
            <h4 className="font-bold text-xs md:text-sm text-[#1B4332] line-clamp-1">{citizens[1].name}</h4>
            <p className="text-[10px] md:text-xs text-[#52796F]">{citizens[1].assignedWard || "Ward 04"}</p>
            <div className="px-2.5 py-1 rounded-full bg-slate-100 text-slate-700 text-xs font-bold">
              {citizens[1].impactScore} pts
            </div>
          </div>
        )}

        {/* Rank 1 (Gold) */}
        {citizens[0] && (
          <div className="bg-gradient-to-b from-[#FEF3C7] to-white rounded-2xl p-5 md:p-8 border-2 border-amber-300 shadow-md text-center space-y-2.5 flex flex-col items-center transform -translate-y-2">
            <div className="w-14 h-14 md:w-20 md:h-20 rounded-full bg-amber-400 text-amber-950 flex items-center justify-center font-extrabold text-2xl border-4 border-amber-200 shadow-md relative">
              {citizens[0].name.charAt(0)}
              <div className="absolute -top-3 -right-1 w-8 h-8 rounded-full bg-amber-500 text-white text-xs font-black flex items-center justify-center shadow-sm">
                👑
              </div>
            </div>
            <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-amber-200 text-amber-900">
              Ward 02 Eco-Champion
            </span>
            <h4 className="font-extrabold text-sm md:text-base text-[#1B4332]">{citizens[0].name}</h4>
            <p className="text-xs text-[#52796F]">{citizens[0].assignedWard || "Ward 02"}</p>
            <div className="px-3 py-1.5 rounded-full bg-amber-400 text-amber-950 text-xs md:text-sm font-black shadow-xs">
              {citizens[0].impactScore} pts
            </div>
          </div>
        )}

        {/* Rank 3 (Bronze) */}
        {citizens[2] && (
          <div className="bg-white rounded-2xl p-4 md:p-6 border border-[#E2ECE6] shadow-sm text-center space-y-2 flex flex-col items-center">
            <div className="w-12 h-12 md:w-16 md:h-16 rounded-full bg-amber-100 text-amber-800 flex items-center justify-center font-bold text-lg border-2 border-amber-300 shadow-sm relative">
              {citizens[2].name.charAt(0)}
              <div className="absolute -top-2 -right-1 w-6 h-6 rounded-full bg-amber-700 text-white text-xs font-bold flex items-center justify-center">
                3
              </div>
            </div>
            <h4 className="font-bold text-xs md:text-sm text-[#1B4332] line-clamp-1">{citizens[2].name}</h4>
            <p className="text-[10px] md:text-xs text-[#52796F]">{citizens[2].assignedWard || "Ward 04"}</p>
            <div className="px-2.5 py-1 rounded-full bg-amber-50 text-amber-900 text-xs font-bold">
              {citizens[2].impactScore} pts
            </div>
          </div>
        )}
      </div>

      {/* Leaderboard Table */}
      <div className="bg-white rounded-2xl border border-[#E2ECE6] overflow-hidden shadow-sm">
        <div className="p-4 bg-[#F7FAF8] border-b border-[#E2ECE6] flex items-center justify-between">
          <h3 className="font-bold text-xs text-[#1B4332] uppercase tracking-wider">
            All Verified Contributors
          </h3>
          <span className="text-xs text-[#52796F]">Ranked by Impact Score</span>
        </div>

        <div className="divide-y divide-[#E2ECE6]">
          {citizens.map((citizen, idx) => {
            const isMe = citizen.id === currentUser.id;
            return (
              <div
                key={citizen.id}
                className={`p-4 flex items-center justify-between gap-4 transition-colors ${
                  isMe ? "bg-[#E8F5E9]/60 font-semibold" : "hover:bg-[#F7FAF8]"
                }`}
              >
                <div className="flex items-center gap-3.5">
                  <span className="w-6 text-center font-bold text-sm text-[#52796F]">
                    #{idx + 1}
                  </span>
                  <div className="w-10 h-10 rounded-full bg-[#2D6A4F] text-white flex items-center justify-center font-bold text-xs">
                    {citizen.name.charAt(0)}
                  </div>
                  <div>
                    <div className="flex items-center gap-2">
                      <p className="text-xs md:text-sm font-bold text-[#1B4332]">{citizen.name}</p>
                      {isMe && (
                        <span className="text-[10px] font-bold px-1.5 py-0.5 rounded bg-[#2D6A4F] text-white">
                          YOU
                        </span>
                      )}
                    </div>
                    <p className="text-[11px] text-[#52796F] flex items-center gap-1">
                      <MapPin className="w-3 h-3" /> {citizen.assignedWard || "Ward 04"}
                    </p>
                  </div>
                </div>

                <div className="text-right">
                  <p className="text-xs md:text-sm font-extrabold text-[#2D6A4F]">
                    {citizen.impactScore} Pts
                  </p>
                  <p className="text-[10px] text-[#52796F]">{citizen.credits} Credits</p>
                </div>
              </div>
            );
          })}
        </div>
      </div>
    </div>
  );
};
