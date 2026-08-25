import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { Reward, Redemption } from "../../types";
import {
  Coins,
  QrCode,
  Tag,
  ArrowRight,
  CheckCircle,
  Clock,
  Sparkles,
  Award,
  CreditCard,
  ShoppingBag,
  Zap,
  Bus,
  FileText,
  Utensils,
  Sun
} from "lucide-react";

export const CivicWalletView: React.FC = () => {
  const { currentUser, rewards, redemptions, transactions, redeemReward } = useCivicLoop();
  const [selectedCategory, setSelectedCategory] = useState<string>("ALL");
  const [activeVoucher, setActiveVoucher] = useState<Redemption | null>(null);
  const [isRedeeming, setIsRedeeming] = useState<boolean>(false);

  const categories = ["ALL", "Public Transit", "Eco Goods", "Civic Utilities", "Food & Beverage", "Clean Energy"];

  const filteredRewards = rewards.filter((r) =>
    selectedCategory === "ALL" ? true : r.category === selectedCategory
  );

  const handleRedeem = async (reward: Reward) => {
    if (currentUser.credits < reward.creditsCost) {
      alert("Insufficient Civic Credits to redeem this reward.");
      return;
    }
    setIsRedeeming(true);
    try {
      const redemption = await redeemReward(reward.id);
      if (redemption) {
        setActiveVoucher(redemption);
      }
    } catch (e) {
      console.error(e);
    } finally {
      setIsRedeeming(false);
    }
  };

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Wallet Balance Hero Card */}
      <div className="bg-gradient-to-br from-[#1B4332] via-[#2D6A4F] to-[#143225] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/30 relative overflow-hidden">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <span className="px-3 py-1 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC] border border-[#52B788]/40">
              Civic Eco-Credit Ledger
            </span>
            <h1 className="text-2xl md:text-3xl font-extrabold">Civic Wallet & Benefits</h1>
            <p className="text-[#D8F3DC] text-sm max-w-lg">
              Earn credits by reporting waste and validating cleanups. 1 Civic Credit = ₹1.00 real municipal purchasing power.
            </p>
          </div>

          <div className="bg-[#142D21]/90 backdrop-blur-md p-6 rounded-2xl border border-[#52B788]/40 shadow-inner text-center md:text-right">
            <p className="text-xs font-bold text-[#B7E4C7] uppercase tracking-wider">
              Total Spendable Balance
            </p>
            <div className="flex items-center justify-center md:justify-end gap-2 mt-1">
              <Coins className="w-8 h-8 text-[#FBBF24]" />
              <span className="text-4xl font-black text-white">{currentUser.credits}</span>
              <span className="text-sm text-[#A7F3D0] font-bold">pts</span>
            </div>
            <p className="text-xs text-[#86EFAC] mt-1 font-medium">
              ≈ ₹{currentUser.credits}.00 Real Municipal Value
            </p>
          </div>
        </div>
      </div>

      {/* Rewards Category Tabs */}
      <div className="space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-bold text-[#1B4332] flex items-center gap-2">
            <ShoppingBag className="w-5 h-5 text-[#2D6A4F]" />
            Municipal Rewards Marketplace
          </h2>
          <span className="text-xs text-[#52796F]">
            {filteredRewards.length} Partner Rewards Available
          </span>
        </div>

        <div className="flex flex-wrap gap-2">
          {categories.map((cat) => (
            <button
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              className={`px-3.5 py-1.5 rounded-xl text-xs font-bold transition-all cursor-pointer ${
                selectedCategory === cat
                  ? "bg-[#1B4332] text-white shadow-xs"
                  : "bg-white text-[#52796F] border border-[#D8E5DD] hover:bg-[#F1F6F3]"
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Rewards Cards Grid */}
      <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-6">
        {filteredRewards.map((reward) => {
          const canAfford = currentUser.credits >= reward.creditsCost;
          return (
            <div
              key={reward.id}
              className="bg-white rounded-2xl border border-[#E2ECE6] overflow-hidden shadow-sm hover:border-[#2D6A4F] hover:shadow-md transition-all flex flex-col justify-between"
            >
              <div>
                <div className="relative h-40 overflow-hidden bg-gray-100">
                  <img
                    src={reward.imageUrl}
                    alt={reward.title}
                    className="w-full h-full object-cover"
                  />
                  <span className="absolute top-2.5 right-2.5 bg-[#1B4332]/90 backdrop-blur-xs text-[#FBBF24] font-black text-xs px-2.5 py-1 rounded-lg border border-[#52B788]/40 shadow-xs flex items-center gap-1">
                    <Coins className="w-3.5 h-3.5" /> {reward.creditsCost} pts
                  </span>
                  <span className="absolute bottom-2.5 left-2.5 bg-black/60 backdrop-blur-xs text-white text-[10px] font-bold px-2 py-0.5 rounded-md">
                    {reward.category}
                  </span>
                </div>

                <div className="p-5 space-y-2">
                  <h3 className="font-bold text-sm text-[#1B4332] line-clamp-1">
                    {reward.title}
                  </h3>
                  <p className="text-xs text-[#52796F] line-clamp-2">
                    {reward.description}
                  </p>
                  <p className="text-[11px] text-[#2D6A4F] font-semibold">
                    Partner: {reward.partner}
                  </p>
                </div>
              </div>

              <div className="p-5 pt-0">
                <button
                  disabled={!canAfford || isRedeeming}
                  onClick={() => handleRedeem(reward)}
                  className={`w-full py-2.5 rounded-xl font-bold text-xs flex items-center justify-center gap-2 shadow-xs transition-all cursor-pointer ${
                    canAfford
                      ? "bg-[#1B4332] hover:bg-[#2D6A4F] text-white"
                      : "bg-gray-100 text-gray-400 cursor-not-allowed border border-gray-200"
                  }`}
                >
                  {canAfford ? (
                    <>
                      <Tag className="w-3.5 h-3.5" /> Redeem Voucher ({reward.creditsCost} pts)
                    </>
                  ) : (
                    `Need ${reward.creditsCost - currentUser.credits} More Credits`
                  )}
                </button>
              </div>
            </div>
          );
        })}
      </div>

      {/* Active Vouchers & Redemptions */}
      {redemptions.length > 0 && (
        <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
          <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
            <QrCode className="w-4 h-4 text-[#2D6A4F]" />
            Your Active Reward Vouchers
          </h3>

          <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
            {redemptions.map((red) => (
              <div
                key={red.id}
                onClick={() => setActiveVoucher(red)}
                className="p-4 rounded-xl bg-[#F7FAF8] border border-[#52B788]/40 hover:border-[#2D6A4F] cursor-pointer transition-all space-y-2 shadow-xs"
              >
                <div className="flex items-center justify-between">
                  <span className="text-[10px] font-bold px-2 py-0.5 rounded bg-[#E8F5E9] text-[#2D6A4F]">
                    ACTIVE
                  </span>
                  <span className="text-[11px] font-mono text-[#52796F]">
                    {new Date(red.timestamp).toLocaleDateString()}
                  </span>
                </div>
                <h4 className="font-bold text-xs text-[#1B4332] line-clamp-1">
                  {red.rewardTitle}
                </h4>
                <div className="p-2 rounded-lg bg-white border border-[#D8E5DD] font-mono text-center text-xs font-bold text-[#1B4332]">
                  {red.redemptionCode}
                </div>
                <p className="text-[10px] text-center text-[#52796F]">
                  Tap to display Cashier QR Code
                </p>
              </div>
            ))}
          </div>
        </div>
      )}

      {/* Credit Ledger Transaction History */}
      <div className="bg-white rounded-2xl p-6 border border-[#E2ECE6] shadow-sm space-y-4">
        <h3 className="font-bold text-sm text-[#1B4332] flex items-center gap-2">
          <FileText className="w-4 h-4 text-[#2D6A4F]" />
          Credit Activity Ledger
        </h3>

        <div className="divide-y divide-[#E2ECE6]">
          {transactions.map((tx) => (
            <div key={tx.id} className="py-3 flex items-center justify-between gap-4">
              <div>
                <p className="text-xs font-bold text-[#1B4332]">{tx.reason}</p>
                <p className="text-[10px] text-[#52796F]">
                  {new Date(tx.timestamp).toLocaleString()}
                </p>
              </div>

              <span
                className={`text-xs font-bold px-2.5 py-1 rounded-lg flex items-center gap-1 ${
                  tx.isPositive
                    ? "bg-[#E8F5E9] text-[#2D6A4F]"
                    : "bg-[#FEE2E2] text-red-700"
                }`}
              >
                {tx.isPositive ? "+" : "-"}
                {tx.amount} pts
              </span>
            </div>
          ))}
        </div>
      </div>

      {/* Voucher Display Modal */}
      {activeVoucher && (
        <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs">
          <div className="w-full max-w-sm bg-white rounded-3xl p-6 shadow-2xl border border-[#E2ECE6] text-center space-y-4 animate-in zoom-in-95">
            <div className="w-12 h-12 rounded-full bg-[#E8F5E9] text-[#2D6A4F] flex items-center justify-center mx-auto">
              <QrCode className="w-6 h-6" />
            </div>

            <div>
              <h3 className="font-bold text-base text-[#1B4332]">
                {activeVoucher.rewardTitle}
              </h3>
              <p className="text-xs text-[#52796F] mt-0.5">
                Partner: {activeVoucher.partner}
              </p>
            </div>

            {/* Generated QR visual code */}
            <div className="bg-[#F7FAF8] p-4 rounded-2xl border border-[#D8E5DD] flex flex-col items-center justify-center">
              <div className="w-36 h-36 bg-white p-2 border border-gray-300 rounded-xl shadow-xs flex items-center justify-center">
                <QrCode className="w-32 h-32 text-[#1B4332]" />
              </div>
              <p className="mt-3 font-mono font-bold text-sm tracking-widest text-[#1B4332]">
                {activeVoucher.redemptionCode}
              </p>
            </div>

            <p className="text-[11px] text-[#52796F]">
              Present this QR code or code at counter checkout.
            </p>

            <button
              onClick={() => setActiveVoucher(null)}
              className="w-full py-2.5 rounded-xl bg-[#1B4332] text-white text-xs font-bold cursor-pointer hover:bg-[#2D6A4F]"
            >
              Done
            </button>
          </div>
        </div>
      )}
    </div>
  );
};
