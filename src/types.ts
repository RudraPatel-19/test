export enum Role {
  CITIZEN = "CITIZEN",
  WORKER = "WORKER",
  ADMIN = "ADMIN"
}

export enum WasteCategory {
  ORGANIC = "ORGANIC",
  RECYCLABLE = "RECYCLABLE",
  HAZARDOUS = "HAZARDOUS",
  CONSTRUCTION = "CONSTRUCTION",
  MIXED_MUNICIPAL = "MIXED_MUNICIPAL"
}

export enum Priority {
  LOW = "LOW",
  MEDIUM = "MEDIUM",
  HIGH = "HIGH",
  CRITICAL = "CRITICAL"
}

export enum ReportStatus {
  SUBMITTED = "SUBMITTED",
  AI_VALIDATED = "AI_VALIDATED",
  DISPATCHED = "DISPATCHED",
  IN_PROGRESS = "IN_PROGRESS",
  CLEANED_PENDING_CONFIRMATION = "CLEANED_PENDING_CONFIRMATION",
  RESOLVED = "RESOLVED",
  DISMISSED = "DISMISSED"
}

export enum TicketStatus {
  ASSIGNED = "ASSIGNED",
  EN_ROUTE = "EN_ROUTE",
  ARRIVED = "ARRIVED",
  IN_PROGRESS = "IN_PROGRESS",
  COMPLETED = "COMPLETED",
  VERIFIED = "VERIFIED"
}

export interface User {
  id: string;
  name: string;
  email: string;
  phone?: string;
  role: Role;
  credits: number;
  impactScore: number;
  assignedWard?: string;
  avatarUrl?: string;
}

export interface Report {
  id: string;
  citizenId: string;
  citizenName: string;
  imageUrl: string;
  category: WasteCategory;
  description: string;
  latitude: number;
  longitude: number;
  address: string;
  ward: string;
  priority: Priority;
  status: ReportStatus;
  estimatedVolumeKg: number;
  hazardRating: string;
  aiTrustScore: number;
  timestamp: string;
}

export interface Ticket {
  id: string;
  reportId: string;
  workerId?: string;
  workerName?: string;
  citizenName: string;
  category: WasteCategory;
  priority: Priority;
  status: TicketStatus;
  address: string;
  ward: string;
  latitude: number;
  longitude: number;
  distanceKm: number;
  beforeImageUrl: string;
  afterImageUrl?: string;
  createdAt: string;
  updatedAt: string;
  estimatedTimeMins?: number;
  verificationConfidence?: number;
}

export interface SanitationWorker {
  id: string;
  name: string;
  phone: string;
  ward: string;
  latitude: number;
  longitude: number;
  isAvailable: boolean;
  completedTasks: number;
  avgResponseTimeMinutes: number;
  currentTicketId?: string;
}

export interface Reward {
  id: string;
  title: string;
  description: string;
  partner: string;
  creditsCost: number;
  category: string;
  terms?: string;
  imageUrl?: string;
}

export interface Redemption {
  id: string;
  userId: string;
  rewardId: string;
  rewardTitle: string;
  partner: string;
  redemptionCode: string;
  timestamp: string;
  status: "ACTIVE" | "USED";
}

export interface CreditTransaction {
  id: string;
  userId: string;
  amount: number;
  isPositive: boolean;
  reason: string;
  timestamp: string;
}

export interface KPIData {
  cleanlinessScore: number;
  totalReports: number;
  resolvedReports: number;
  activeWorkersCount: number;
  co2DivertedKg: number;
  avgResolutionTimeMins: number;
}

export const CATEGORY_INFO: Record<WasteCategory, { name: string; color: string; bg: string; icon: string }> = {
  [WasteCategory.ORGANIC]: {
    name: "Organic Compost",
    color: "#2D6A4F",
    bg: "#D8F3DC",
    icon: "Leaf"
  },
  [WasteCategory.RECYCLABLE]: {
    name: "Dry Recyclables",
    color: "#1B4332",
    bg: "#B7E4C7",
    icon: "Recycle"
  },
  [WasteCategory.HAZARDOUS]: {
    name: "Hazardous / E-Waste",
    color: "#DC2626",
    bg: "#FEE2E2",
    icon: "AlertTriangle"
  },
  [WasteCategory.CONSTRUCTION]: {
    name: "Construction Debris",
    color: "#D97706",
    bg: "#FEF3C7",
    icon: "Hammer"
  },
  [WasteCategory.MIXED_MUNICIPAL]: {
    name: "Mixed Municipal",
    color: "#4B5563",
    bg: "#F3F4F6",
    icon: "Trash2"
  }
};
