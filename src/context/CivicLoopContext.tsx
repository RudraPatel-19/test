import React, { createContext, useContext, useState, useEffect } from "react";
import {
  User,
  Role,
  WasteCategory,
  Priority,
  ReportStatus,
  TicketStatus,
  Report,
  Ticket,
  SanitationWorker,
  Reward,
  Redemption,
  CreditTransaction,
  KPIData
} from "../types";
import {
  INITIAL_USERS,
  INITIAL_WORKERS,
  INITIAL_REPORTS,
  INITIAL_TICKETS,
  INITIAL_REWARDS,
  INITIAL_TRANSACTIONS
} from "../data/mockData";
import confetti from "canvas-confetti";

interface CivicLoopContextType {
  currentUser: User;
  users: User[];
  reports: Report[];
  tickets: Ticket[];
  workers: SanitationWorker[];
  rewards: Reward[];
  redemptions: Redemption[];
  transactions: CreditTransaction[];
  kpiData: KPIData;
  activeTicket: Ticket | null;
  switchRole: (role: Role) => void;
  loginUser: (email: string, role: Role) => boolean;
  setAuthenticatedUser: (user: User) => void;
  logout: () => void;
  submitReport: (params: {
    imageUrl: string;
    description: string;
    category?: WasteCategory;
    latitude: number;
    longitude: number;
    address: string;
    ward: string;
  }) => Promise<Report>;
  updateTicketStatus: (ticketId: string, status: TicketStatus) => void;
  submitWorkerCleanup: (ticketId: string, afterImageUrl: string) => Promise<boolean>;
  citizenConfirmCleanup: (ticketId: string) => Promise<boolean>;
  reassignWorker: (ticketId: string, workerId: string) => void;
  overrideTicketStatus: (ticketId: string, status: TicketStatus) => void;
  redeemReward: (rewardId: string) => Promise<Redemption | null>;
  addReward: (reward: Omit<Reward, "id">) => void;
  updateReward: (reward: Reward) => void;
  deleteReward: (rewardId: string) => void;
}

const CivicLoopContext = createContext<CivicLoopContextType | undefined>(undefined);

export const CivicLoopProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [users, setUsers] = useState<User[]>(INITIAL_USERS);
  const [currentUser, setCurrentUser] = useState<User>(INITIAL_USERS[0]);
  const [workers, setWorkers] = useState<SanitationWorker[]>(INITIAL_WORKERS);
  const [reports, setReports] = useState<Report[]>(INITIAL_REPORTS);
  const [tickets, setTickets] = useState<Ticket[]>(INITIAL_TICKETS);
  const [rewards, setRewards] = useState<Reward[]>(INITIAL_REWARDS);
  const [redemptions, setRedemptions] = useState<Redemption[]>([]);
  const [transactions, setTransactions] = useState<CreditTransaction[]>(INITIAL_TRANSACTIONS);

  // Switch role helper
  const switchRole = (role: Role) => {
    const matchedUser = users.find((u) => u.role === role) || users[0];
    setCurrentUser(matchedUser);
  };

  const loginUser = (email: string, role: Role) => {
    const user = users.find((u) => u.email.toLowerCase() === email.toLowerCase() && u.role === role);
    if (user) {
      setCurrentUser(user);
      return true;
    }
    // Fallback: update current role
    const fallback = users.find((u) => u.role === role) || {
      id: `user_${Date.now()}`,
      name: email.split("@")[0] || "User",
      email,
      role,
      credits: 500,
      impactScore: 100,
      assignedWard: "Ward 04"
    };
    setCurrentUser(fallback);
    return true;
  };

  const setAuthenticatedUser = (user: User) => {
    setCurrentUser(user);
    if (!users.some((u) => u.id === user.id)) {
      setUsers((prev) => [...prev, user]);
    }
  };

  const logout = () => {
    localStorage.removeItem("civicloop_local_session");
    // Switch to first default citizen or unauthenticated
  };

  // Helper to calculate nearest worker
  const findNearestWorker = (lat: number, lng: number): SanitationWorker => {
    const available = workers.filter((w) => w.isAvailable);
    const candidateList = available.length > 0 ? available : workers;

    let nearest = candidateList[0];
    let minDistance = Number.MAX_VALUE;

    candidateList.forEach((worker) => {
      const dist = Math.hypot(worker.latitude - lat, worker.longitude - lng);
      if (dist < minDistance) {
        minDistance = dist;
        nearest = worker;
      }
    });

    return nearest;
  };

  // Submit report with AI analysis
  const submitReport = async (params: {
    imageUrl: string;
    description: string;
    category?: WasteCategory;
    latitude: number;
    longitude: number;
    address: string;
    ward: string;
  }): Promise<Report> => {
    let aiCategory = params.category || WasteCategory.MIXED_MUNICIPAL;
    let aiPriority = Priority.HIGH;
    let aiTrustScore = 95;
    let estimatedVolumeKg = 35;
    let hazardRating = "LOW";
    let creditsAwarded = 40;

    try {
      const response = await fetch("/api/gemini/analyze", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          imageBase64: params.imageUrl,
          description: params.description,
          address: params.address
        })
      });
      if (response.ok) {
        const data = await response.json();
        if (data.category && WasteCategory[data.category as keyof typeof WasteCategory]) {
          aiCategory = data.category as WasteCategory;
        }
        if (data.priority && Priority[data.priority as keyof typeof Priority]) {
          aiPriority = data.priority as Priority;
        }
        if (data.trustScore) aiTrustScore = data.trustScore;
        if (data.estimatedVolumeKg) estimatedVolumeKg = data.estimatedVolumeKg;
        if (data.hazardRating) hazardRating = data.hazardRating;
        if (data.suggestedCredits) creditsAwarded = data.suggestedCredits;
      }
    } catch (e) {
      console.warn("AI analysis fallback used:", e);
    }

    const newReportId = `rep_${Date.now()}`;
    const newTicketId = `ticket_${Date.now()}`;
    const assignedWorker = findNearestWorker(params.latitude, params.longitude);

    const newReport: Report = {
      id: newReportId,
      citizenId: currentUser.id,
      citizenName: currentUser.name,
      imageUrl: params.imageUrl,
      category: aiCategory,
      description: params.description,
      latitude: params.latitude,
      longitude: params.longitude,
      address: params.address,
      ward: params.ward,
      priority: aiPriority,
      status: ReportStatus.DISPATCHED,
      estimatedVolumeKg,
      hazardRating,
      aiTrustScore,
      timestamp: new Date().toISOString()
    };

    const newTicket: Ticket = {
      id: newTicketId,
      reportId: newReportId,
      workerId: assignedWorker.id,
      workerName: assignedWorker.name,
      citizenName: currentUser.name,
      category: aiCategory,
      priority: aiPriority,
      status: TicketStatus.ASSIGNED,
      address: params.address,
      ward: params.ward,
      latitude: params.latitude,
      longitude: params.longitude,
      distanceKm: 0.9,
      beforeImageUrl: params.imageUrl,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
      estimatedTimeMins: 20,
      verificationConfidence: aiTrustScore
    };

    setReports((prev) => [newReport, ...prev]);
    setTickets((prev) => [newTicket, ...prev]);

    // Update user credits
    setUsers((prev) =>
      prev.map((u) =>
        u.id === currentUser.id
          ? {
              ...u,
              credits: u.credits + creditsAwarded,
              impactScore: u.impactScore + 25
            }
          : u
      )
    );

    setCurrentUser((prev) => ({
      ...prev,
      credits: prev.credits + creditsAwarded,
      impactScore: prev.impactScore + 25
    }));

    // Record transaction
    const newTx: CreditTransaction = {
      id: `tx_${Date.now()}`,
      userId: currentUser.id,
      amount: creditsAwarded,
      isPositive: true,
      reason: `AI Validated Waste Report: ${params.address} (+${creditsAwarded} pts)`,
      timestamp: new Date().toISOString()
    };
    setTransactions((prev) => [newTx, ...prev]);

    // Update worker status
    setWorkers((prev) =>
      prev.map((w) =>
        w.id === assignedWorker.id
          ? { ...w, isAvailable: false, currentTicketId: newTicketId }
          : w
      )
    );

    return newReport;
  };

  const updateTicketStatus = (ticketId: string, status: TicketStatus) => {
    setTickets((prev) =>
      prev.map((t) => (t.id === ticketId ? { ...t, status, updatedAt: new Date().toISOString() } : t))
    );

    // Sync report status
    const ticket = tickets.find((t) => t.id === ticketId);
    if (ticket) {
      const correspondingReportStatus =
        status === TicketStatus.EN_ROUTE || status === TicketStatus.ARRIVED
          ? ReportStatus.DISPATCHED
          : status === TicketStatus.IN_PROGRESS
          ? ReportStatus.IN_PROGRESS
          : status === TicketStatus.COMPLETED
          ? ReportStatus.CLEANED_PENDING_CONFIRMATION
          : status === TicketStatus.VERIFIED
          ? ReportStatus.RESOLVED
          : ReportStatus.DISPATCHED;

      setReports((prev) =>
        prev.map((r) =>
          r.id === ticket.reportId ? { ...r, status: correspondingReportStatus } : r
        )
      );
    }
  };

  const submitWorkerCleanup = async (ticketId: string, afterImageUrl: string): Promise<boolean> => {
    setTickets((prev) =>
      prev.map((t) =>
        t.id === ticketId
          ? {
              ...t,
              status: TicketStatus.COMPLETED,
              afterImageUrl,
              updatedAt: new Date().toISOString()
            }
          : t
      )
    );

    const ticket = tickets.find((t) => t.id === ticketId);
    if (ticket) {
      setReports((prev) =>
        prev.map((r) =>
          r.id === ticket.reportId
            ? { ...r, status: ReportStatus.CLEANED_PENDING_CONFIRMATION }
            : r
        )
      );

      // Increment worker's completed count
      if (ticket.workerId) {
        setWorkers((prev) =>
          prev.map((w) =>
            w.id === ticket.workerId
              ? {
                  ...w,
                  completedTasks: w.completedTasks + 1,
                  isAvailable: true,
                  currentTicketId: undefined
                }
              : w
          )
        );
      }
    }
    return true;
  };

  const citizenConfirmCleanup = async (ticketId: string): Promise<boolean> => {
    const bonusCredits = 30;

    setTickets((prev) =>
      prev.map((t) =>
        t.id === ticketId
          ? { ...t, status: TicketStatus.VERIFIED, updatedAt: new Date().toISOString() }
          : t
      )
    );

    const ticket = tickets.find((t) => t.id === ticketId);
    if (ticket) {
      setReports((prev) =>
        prev.map((r) =>
          r.id === ticket.reportId ? { ...r, status: ReportStatus.RESOLVED } : r
        )
      );
    }

    // Award bonus verification credits to current user
    setUsers((prev) =>
      prev.map((u) =>
        u.id === currentUser.id
          ? {
              ...u,
              credits: u.credits + bonusCredits,
              impactScore: u.impactScore + 40
            }
          : u
      )
    );

    setCurrentUser((prev) => ({
      ...prev,
      credits: prev.credits + bonusCredits,
      impactScore: prev.impactScore + 40
    }));

    // Record ledger transaction
    const newTx: CreditTransaction = {
      id: `tx_${Date.now()}`,
      userId: currentUser.id,
      amount: bonusCredits,
      isPositive: true,
      reason: `Citizen Closed-Loop Verification Bonus: Ticket #${ticketId}`,
      timestamp: new Date().toISOString()
    };
    setTransactions((prev) => [newTx, ...prev]);

    // Trigger celebration confetti
    try {
      confetti({
        particleCount: 80,
        spread: 70,
        origin: { y: 0.6 },
        colors: ["#1B4332", "#2D6A4F", "#52B788", "#FBBF24"]
      });
    } catch (e) {
      // safe fallback
    }

    return true;
  };

  const reassignWorker = (ticketId: string, workerId: string) => {
    const worker = workers.find((w) => w.id === workerId);
    if (!worker) return;

    setTickets((prev) =>
      prev.map((t) =>
        t.id === ticketId
          ? {
              ...t,
              workerId: worker.id,
              workerName: worker.name,
              status: TicketStatus.ASSIGNED,
              updatedAt: new Date().toISOString()
            }
          : t
      )
    );
  };

  const overrideTicketStatus = (ticketId: string, status: TicketStatus) => {
    updateTicketStatus(ticketId, status);
  };

  const redeemReward = async (rewardId: string): Promise<Redemption | null> => {
    const reward = rewards.find((r) => r.id === rewardId);
    if (!reward) return null;
    if (currentUser.credits < reward.creditsCost) return null;

    const voucherCode = `LOOP-${Math.random().toString(36).substring(2, 6).toUpperCase()}-${Math.floor(1000 + Math.random() * 9000)}`;

    const newRedemption: Redemption = {
      id: `red_${Date.now()}`,
      userId: currentUser.id,
      rewardId: reward.id,
      rewardTitle: reward.title,
      partner: reward.partner,
      redemptionCode: voucherCode,
      timestamp: new Date().toISOString(),
      status: "ACTIVE"
    };

    setRedemptions((prev) => [newRedemption, ...prev]);

    // Deduct credits
    setUsers((prev) =>
      prev.map((u) =>
        u.id === currentUser.id
          ? { ...u, credits: u.credits - reward.creditsCost }
          : u
      )
    );

    setCurrentUser((prev) => ({
      ...prev,
      credits: prev.credits - reward.creditsCost
    }));

    // Record ledger transaction
    const newTx: CreditTransaction = {
      id: `tx_${Date.now()}`,
      userId: currentUser.id,
      amount: reward.creditsCost,
      isPositive: false,
      reason: `Redeemed: ${reward.title}`,
      timestamp: new Date().toISOString()
    };
    setTransactions((prev) => [newTx, ...prev]);

    // Trigger celebratory confetti
    try {
      confetti({
        particleCount: 60,
        spread: 60,
        origin: { y: 0.7 },
        colors: ["#52B788", "#D8F3DC", "#FBBF24"]
      });
    } catch (e) {}

    return newRedemption;
  };

  const addReward = (rewardData: Omit<Reward, "id">) => {
    const newReward: Reward = {
      ...rewardData,
      id: `rew_${Date.now()}`
    };
    setRewards((prev) => [newReward, ...prev]);
  };

  const updateReward = (updated: Reward) => {
    setRewards((prev) => prev.map((r) => (r.id === updated.id ? updated : r)));
  };

  const deleteReward = (rewardId: string) => {
    setRewards((prev) => prev.filter((r) => r.id !== rewardId));
  };

  // Active ticket for current worker
  const activeTicket =
    currentUser.role === Role.WORKER
      ? tickets.find(
          (t) =>
            t.status !== TicketStatus.VERIFIED &&
            t.status !== TicketStatus.COMPLETED &&
            (t.workerName === currentUser.name || !t.workerName)
        ) || tickets[0] || null
      : null;

  // Real-time computed KPIs
  const resolvedCount = reports.filter((r) => r.status === ReportStatus.RESOLVED).length;
  const cleanlinessScore = Math.min(
    99,
    Math.round(80 + (resolvedCount / Math.max(1, reports.length)) * 18)
  );

  const kpiData: KPIData = {
    cleanlinessScore: cleanlinessScore || 94,
    totalReports: reports.length,
    resolvedReports: resolvedCount,
    activeWorkersCount: workers.filter((w) => w.isAvailable).length,
    co2DivertedKg: resolvedCount * 28 + 140,
    avgResolutionTimeMins: 16
  };

  return (
    <CivicLoopContext.Provider
      value={{
        currentUser,
        users,
        reports,
        tickets,
        workers,
        rewards,
        redemptions,
        transactions,
        kpiData,
        activeTicket,
        switchRole,
        loginUser,
        setAuthenticatedUser,
        logout,
        submitReport,
        updateTicketStatus,
        submitWorkerCleanup,
        citizenConfirmCleanup,
        reassignWorker,
        overrideTicketStatus,
        redeemReward,
        addReward,
        updateReward,
        deleteReward
      }}
    >
      {children}
    </CivicLoopContext.Provider>
  );
};

export const useCivicLoop = () => {
  const context = useContext(CivicLoopContext);
  if (!context) {
    throw new Error("useCivicLoop must be used within a CivicLoopProvider");
  }
  return context;
};
