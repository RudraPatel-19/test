import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { SmartCityMap } from "../../components/SmartCityMap";
import { TicketStatus, Priority, WasteCategory, Reward } from "../../types";
import {
  ShieldCheck,
  Truck,
  TrendingUp,
  Activity,
  Users,
  Coins,
  MapPin,
  Clock,
  Plus,
  Trash2,
  Edit2,
  RefreshCw,
  CheckCircle,
  AlertTriangle,
  Flame,
  Layers,
  Sparkles
} from "lucide-react";

export const AdminDashboard: React.FC = () => {
  const {
    kpiData,
    reports,
    tickets,
    workers,
    rewards,
    reassignWorker,
    overrideTicketStatus,
    addReward,
    deleteReward
  } = useCivicLoop();

  const [activeTab, setActiveTab] = useState<"DISPATCH" | "FLEET" | "REWARDS" | "ANALYTICS">("DISPATCH");
  const [selectedTicketId, setSelectedTicketId] = useState<string>(tickets[0]?.id || "");
  const [selectedWorkerId, setSelectedWorkerId] = useState<string>(workers[0]?.id || "");
  const [isAddingReward, setIsAddingReward] = useState<boolean>(false);
  const [newReward, setNewReward] = useState({
    title: "",
    description: "",
    partner: "",
    creditsCost: 500,
    category: "Public Transit",
    imageUrl: "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=400&q=80"
  });

  const handleCreateReward = (e: React.FormEvent) => {
    e.preventDefault();
    if (!newReward.title || !newReward.partner) return;
    addReward(newReward);
    setIsAddingReward(false);
    setNewReward({
      title: "",
      description: "",
      partner: "",
      creditsCost: 500,
      category: "Public Transit",
      imageUrl: "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=400&q=80"
    });
  };

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Municipal Admin Command Banner */}
      <div className="bg-gradient-to-r from-[#1B4332] via-[#2D6A4F] to-[#143225] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/30">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <span className="px-2.5 py-0.5 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC]">
                City Command Center
              </span>
              <span className="text-xs text-[#B7E4C7]">• Central Headquarters</span>
            </div>
            <h1 className="text-2xl md:text-3xl font-extrabold">
              Municipal Waste Operations Command
            </h1>
            <p className="text-xs md:text-sm text-[#D8F3DC]">
              Autonomous SLA Monitoring, Dynamic Fleet Routing & Civic Credit Economy.
            </p>
          </div>

          <div className="flex items-center gap-3">
            <div className="bg-[#142D21]/90 backdrop-blur-md p-4 rounded-2xl border border-[#52B788]/30 text-center">
              <p className="text-[10px] font-bold text-[#B7E4C7] uppercase">Cleanliness SLA</p>
              <p className="text-2xl font-black text-[#86EFAC] mt-0.5">{kpiData.cleanlinessScore}%</p>
            </div>
            <div className="bg-[#142D21]/90 backdrop-blur-md p-4 rounded-2xl border border-[#52B788]/30 text-center">
              <p className="text-[10px] font-bold text-[#B7E4C7] uppercase">CO₂ Diverted</p>
              <p className="text-2xl font-black text-[#FBBF24] mt-0.5">{kpiData.co2DivertedKg} kg</p>
            </div>
          </div>
        </div>
      </div>

      {/* KPI Metric Cards */}
      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="bg-white p-5 rounded-2xl border border-[#E2ECE6] shadow-xs">
          <p className="text-[11px] font-bold text-[#52796F] uppercase">Total Incidents</p>
          <div className="flex items-center justify-between mt-1">
            <span className="text-2xl font-black text-[#1B4332]">{kpiData.totalReports}</span>
            <Activity className="w-5 h-5 text-[#2D6A4F]" />
          </div>
          <p className="text-[10px] text-[#2D6A4F] mt-1 font-semibold">100% AI Validated</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-[#E2ECE6] shadow-xs">
          <p className="text-[11px] font-bold text-[#52796F] uppercase">Resolved Loops</p>
          <div className="flex items-center justify-between mt-1">
            <span className="text-2xl font-black text-emerald-700">{kpiData.resolvedReports}</span>
            <CheckCircle className="w-5 h-5 text-emerald-600" />
          </div>
          <p className="text-[10px] text-emerald-700 mt-1 font-semibold">Citizen Confirmed</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-[#E2ECE6] shadow-xs">
          <p className="text-[11px] font-bold text-[#52796F] uppercase">Active Fleet</p>
          <div className="flex items-center justify-between mt-1">
            <span className="text-2xl font-black text-[#1B4332]">{kpiData.activeWorkersCount} Units</span>
            <Truck className="w-5 h-5 text-[#2D6A4F]" />
          </div>
          <p className="text-[10px] text-[#2D6A4F] mt-1 font-semibold">On-Duty GPS Tracked</p>
        </div>

        <div className="bg-white p-5 rounded-2xl border border-[#E2ECE6] shadow-xs">
          <p className="text-[11px] font-bold text-[#52796F] uppercase">Avg Resolution SLA</p>
          <div className="flex items-center justify-between mt-1">
            <span className="text-2xl font-black text-[#D97706]">{kpiData.avgResolutionTimeMins}m</span>
            <Clock className="w-5 h-5 text-[#D97706]" />
          </div>
          <p className="text-[10px] text-[#D97706] mt-1 font-semibold">Under 30m Target</p>
        </div>
      </div>

      {/* Admin Module Navigation Tabs */}
      <div className="flex gap-2 border-b border-[#E2ECE6] pb-3">
        {[
          { id: "DISPATCH", label: "Smart Dispatch & GIS Grid" },
          { id: "FLEET", label: "Sanitation Fleet Units" },
          { id: "REWARDS", label: "Rewards Catalog Config" },
          { id: "ANALYTICS", label: "Ward Segregation Analytics" }
        ].map((tab) => (
          <button
            key={tab.id}
            onClick={() => setActiveTab(tab.id as any)}
            className={`px-4 py-2 rounded-xl text-xs font-bold transition-all cursor-pointer ${
              activeTab === tab.id
                ? "bg-[#1B4332] text-white shadow-xs"
                : "bg-white text-[#52796F] hover:bg-[#F1F6F3] border border-[#E2ECE6]"
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {/* Module 1: Dispatch & GIS Grid */}
      {activeTab === "DISPATCH" && (
        <div className="space-y-6">
          <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-bold text-sm text-[#1B4332]">
                  Live Smart City GIS Dispatch Grid
                </h3>
                <p className="text-xs text-[#52796F]">
                  Real-time ticket clusters, sanitation fleet locations & hot zones.
                </p>
              </div>
            </div>

            <SmartCityMap
              reports={reports}
              tickets={tickets}
              workers={workers}
              height="320px"
              showLayerFilters={true}
            />
          </div>

          {/* Manual Dispatch Override Panel */}
          <div className="bg-white rounded-3xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
            <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
              <RefreshCw className="w-4 h-4 text-[#2D6A4F]" />
              Manual Dispatch Reassignment & Priority Override
            </h3>

            <div className="grid sm:grid-cols-3 gap-4">
              <div className="space-y-1.5">
                <label className="text-xs font-bold text-[#1B4332]">Select Active Ticket</label>
                <select
                  value={selectedTicketId}
                  onChange={(e) => setSelectedTicketId(e.target.value)}
                  className="w-full p-2.5 rounded-xl border border-[#D8E5DD] text-xs font-medium bg-white"
                >
                  {tickets.map((t) => (
                    <option key={t.id} value={t.id}>
                      #{t.id} - {t.address} ({t.status})
                    </option>
                  ))}
                </select>
              </div>

              <div className="space-y-1.5">
                <label className="text-xs font-bold text-[#1B4332]">Reassign Worker</label>
                <select
                  value={selectedWorkerId}
                  onChange={(e) => setSelectedWorkerId(e.target.value)}
                  className="w-full p-2.5 rounded-xl border border-[#D8E5DD] text-xs font-medium bg-white"
                >
                  {workers.map((w) => (
                    <option key={w.id} value={w.id}>
                      {w.name} ({w.ward} - {w.isAvailable ? "Available" : "Busy"})
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex items-end">
                <button
                  onClick={() => {
                    reassignWorker(selectedTicketId, selectedWorkerId);
                    alert("Ticket successfully reassigned!");
                  }}
                  className="w-full py-2.5 rounded-xl bg-[#2D6A4F] hover:bg-[#1B4332] text-white text-xs font-bold shadow-xs transition-all cursor-pointer"
                >
                  Apply Reassignment
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {/* Module 2: Fleet Units */}
      {activeTab === "FLEET" && (
        <div className="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
          {workers.map((worker) => (
            <div
              key={worker.id}
              className="bg-white rounded-2xl p-5 border border-[#E2ECE6] shadow-xs space-y-3"
            >
              <div className="flex items-center justify-between">
                <div className="w-10 h-10 rounded-xl bg-[#1B4332] text-white flex items-center justify-center font-bold text-sm">
                  {worker.name.charAt(0)}
                </div>
                <span
                  className={`text-[10px] font-bold px-2 py-0.5 rounded-full ${
                    worker.isAvailable ? "bg-[#E8F5E9] text-[#2D6A4F]" : "bg-[#FEF3C7] text-[#92400E]"
                  }`}
                >
                  {worker.isAvailable ? "AVAILABLE" : "ON TASK"}
                </span>
              </div>

              <div>
                <h4 className="font-bold text-sm text-[#1B4332]">{worker.name}</h4>
                <p className="text-xs text-[#52796F]">{worker.ward} • {worker.phone}</p>
              </div>

              <div className="grid grid-cols-2 gap-2 text-center pt-1 border-t border-[#E2ECE6]">
                <div className="p-1.5 rounded-lg bg-[#F7FAF8]">
                  <p className="text-[10px] text-[#52796F]">Cleanups</p>
                  <p className="text-xs font-bold text-[#1B4332]">{worker.completedTasks}</p>
                </div>
                <div className="p-1.5 rounded-lg bg-[#F7FAF8]">
                  <p className="text-[10px] text-[#52796F]">Avg SLA</p>
                  <p className="text-xs font-bold text-[#D97706]">{worker.avgResponseTimeMinutes}m</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Module 3: Rewards Management */}
      {activeTab === "REWARDS" && (
        <div className="space-y-6">
          <div className="flex items-center justify-between">
            <h3 className="font-bold text-sm text-[#1B4332]">
              Civic Credit Rewards Marketplace Catalog ({rewards.length})
            </h3>
            <button
              onClick={() => setIsAddingReward(true)}
              className="px-4 py-2 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white text-xs font-bold flex items-center gap-1.5 shadow-xs transition-all cursor-pointer"
            >
              <Plus className="w-4 h-4" /> Add Partner Voucher
            </button>
          </div>

          {/* Add Reward Form */}
          {isAddingReward && (
            <form
              onSubmit={handleCreateReward}
              className="bg-white p-6 rounded-2xl border-2 border-[#52B788] shadow-md space-y-4 animate-in fade-in"
            >
              <h4 className="font-bold text-sm text-[#1B4332]">Add New Reward Voucher</h4>
              <div className="grid sm:grid-cols-2 gap-4">
                <input
                  type="text"
                  placeholder="Reward Title (e.g. Free Coffee Coupon)"
                  value={newReward.title}
                  onChange={(e) => setNewReward({ ...newReward, title: e.target.value })}
                  required
                  className="p-2.5 rounded-xl border border-[#D8E5DD] text-xs"
                />
                <input
                  type="text"
                  placeholder="Partner Name (e.g. Metro Rail Corp)"
                  value={newReward.partner}
                  onChange={(e) => setNewReward({ ...newReward, partner: e.target.value })}
                  required
                  className="p-2.5 rounded-xl border border-[#D8E5DD] text-xs"
                />
                <input
                  type="number"
                  placeholder="Credits Cost (e.g. 500)"
                  value={newReward.creditsCost}
                  onChange={(e) => setNewReward({ ...newReward, creditsCost: Number(e.target.value) })}
                  required
                  className="p-2.5 rounded-xl border border-[#D8E5DD] text-xs"
                />
                <select
                  value={newReward.category}
                  onChange={(e) => setNewReward({ ...newReward, category: e.target.value })}
                  className="p-2.5 rounded-xl border border-[#D8E5DD] text-xs bg-white"
                >
                  <option value="Public Transit">Public Transit</option>
                  <option value="Eco Goods">Eco Goods</option>
                  <option value="Civic Utilities">Civic Utilities</option>
                  <option value="Food & Beverage">Food & Beverage</option>
                  <option value="Clean Energy">Clean Energy</option>
                </select>
                <input
                  type="text"
                  placeholder="Description"
                  value={newReward.description}
                  onChange={(e) => setNewReward({ ...newReward, description: e.target.value })}
                  className="sm:col-span-2 p-2.5 rounded-xl border border-[#D8E5DD] text-xs"
                />
              </div>

              <div className="flex justify-end gap-2">
                <button
                  type="button"
                  onClick={() => setIsAddingReward(false)}
                  className="px-4 py-2 rounded-xl text-xs font-bold text-gray-500 hover:bg-gray-100"
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="px-4 py-2 rounded-xl bg-[#1B4332] text-white text-xs font-bold"
                >
                  Save Reward
                </button>
              </div>
            </form>
          )}

          {/* Reward Catalog Table */}
          <div className="bg-white rounded-2xl border border-[#E2ECE6] overflow-hidden shadow-xs">
            <div className="divide-y divide-[#E2ECE6]">
              {rewards.map((reward) => (
                <div
                  key={reward.id}
                  className="p-4 flex items-center justify-between gap-4 hover:bg-[#F7FAF8]"
                >
                  <div className="flex items-center gap-3">
                    <img
                      src={reward.imageUrl}
                      alt={reward.title}
                      className="w-12 h-12 rounded-xl object-cover border border-[#D8E5DD]"
                    />
                    <div>
                      <h4 className="font-bold text-xs text-[#1B4332]">{reward.title}</h4>
                      <p className="text-[11px] text-[#52796F]">{reward.partner} • {reward.category}</p>
                    </div>
                  </div>

                  <div className="flex items-center gap-4">
                    <span className="text-xs font-bold text-[#F59E0B]">
                      {reward.creditsCost} Credits
                    </span>
                    <button
                      onClick={() => deleteReward(reward.id)}
                      className="p-2 rounded-lg text-red-600 hover:bg-red-50 transition-colors"
                      title="Delete Reward"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}

      {/* Module 4: Ward Segregation Analytics */}
      {activeTab === "ANALYTICS" && (
        <div className="grid sm:grid-cols-2 gap-6">
          <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-xs space-y-4">
            <h3 className="font-bold text-sm text-[#1B4332]">
              Waste Stream Volume Distribution
            </h3>

            <div className="space-y-3">
              {[
                { name: "Dry Recyclables (Plastics, Cardboard)", pct: 42, color: "bg-[#2D6A4F]" },
                { name: "Organic Compost & Wet Waste", pct: 36, color: "bg-[#52B788]" },
                { name: "Construction Rubble / Debris", pct: 14, color: "bg-[#D97706]" },
                { name: "Hazardous / E-Waste", pct: 8, color: "bg-red-600" }
              ].map((item, idx) => (
                <div key={idx} className="space-y-1">
                  <div className="flex justify-between text-xs font-bold text-[#1B4332]">
                    <span>{item.name}</span>
                    <span>{item.pct}%</span>
                  </div>
                  <div className="h-2 rounded-full bg-[#E2ECE6] overflow-hidden">
                    <div
                      className={`h-full ${item.color} rounded-full`}
                      style={{ width: `${item.pct}%` }}
                    />
                  </div>
                </div>
              ))}
            </div>
          </div>

          <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-xs space-y-4">
            <h3 className="font-bold text-sm text-[#1B4332]">
              Ward Resolution & SLA Health Matrix
            </h3>

            <div className="space-y-3">
              {[
                { ward: "Ward 04 (Indiranagar / MG Road)", score: 98, status: "EXCELLENT" },
                { ward: "Ward 02 (Koramangala)", score: 94, status: "OPTIMAL" },
                { ward: "Ward 01 (Central Business Dist.)", score: 91, status: "HEALTHY" },
                { ward: "Ward 08 (Whitefield)", score: 86, status: "NEEDS SWEEP" }
              ].map((w, idx) => (
                <div
                  key={idx}
                  className="p-3 rounded-xl bg-[#F7FAF8] border border-[#E2ECE6] flex items-center justify-between"
                >
                  <div>
                    <h4 className="text-xs font-bold text-[#1B4332]">{w.ward}</h4>
                    <p className="text-[10px] text-[#52796F]">Cleanliness SLA Index</p>
                  </div>
                  <div className="text-right">
                    <span className="text-sm font-black text-[#2D6A4F]">{w.score}%</span>
                    <p className="text-[9px] font-bold text-[#52796F]">{w.status}</p>
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
