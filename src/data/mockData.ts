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
  CreditTransaction
} from "../types";

export const INITIAL_USERS: User[] = [
  {
    id: "user_citizen_01",
    name: "Priya Sharma",
    email: "priya.sharma@civicloop.org",
    phone: "+91 98765 43210",
    role: Role.CITIZEN,
    credits: 1450,
    impactScore: 280,
    assignedWard: "Ward 04 (Indiranagar / MG Road)"
  },
  {
    id: "user_worker_01",
    name: "Rajesh Kumar",
    email: "rajesh.worker@civicloop.gov",
    phone: "+91 98112 34567",
    role: Role.WORKER,
    credits: 820,
    impactScore: 540,
    assignedWard: "Ward 04"
  },
  {
    id: "user_admin_01",
    name: "Commissioner Mehta",
    email: "commissioner@metrocity.gov",
    phone: "+91 98000 11223",
    role: Role.ADMIN,
    credits: 0,
    impactScore: 990,
    assignedWard: "City Headquarters"
  },
  {
    id: "user_citizen_02",
    name: "Aarav Patel",
    email: "aarav.patel@eco.org",
    role: Role.CITIZEN,
    credits: 2200,
    impactScore: 410,
    assignedWard: "Ward 02 (Koramangala)"
  },
  {
    id: "user_citizen_03",
    name: "Ananya Iyer",
    email: "ananya.iyer@civicloop.org",
    role: Role.CITIZEN,
    credits: 1890,
    impactScore: 360,
    assignedWard: "Ward 04 (Indiranagar)"
  },
  {
    id: "user_citizen_04",
    name: "Rohan Verma",
    email: "rohan.verma@civicloop.org",
    role: Role.CITIZEN,
    credits: 980,
    impactScore: 190,
    assignedWard: "Ward 01 (Central)"
  }
];

export const INITIAL_WORKERS: SanitationWorker[] = [
  {
    id: "worker_01",
    name: "Rajesh Kumar",
    phone: "+91 98112 34567",
    ward: "Ward 04",
    latitude: 12.9725,
    longitude: 77.5950,
    isAvailable: true,
    completedTasks: 42,
    avgResponseTimeMinutes: 14,
    currentTicketId: "ticket_02"
  },
  {
    id: "worker_02",
    name: "Suresh Gowda",
    phone: "+91 98441 55667",
    ward: "Ward 04",
    latitude: 12.9690,
    longitude: 77.5910,
    isAvailable: true,
    completedTasks: 38,
    avgResponseTimeMinutes: 18
  },
  {
    id: "worker_03",
    name: "Manjunath K.",
    phone: "+91 98223 99881",
    ward: "Ward 02",
    latitude: 12.9352,
    longitude: 77.6245,
    isAvailable: false,
    completedTasks: 55,
    avgResponseTimeMinutes: 12
  },
  {
    id: "worker_04",
    name: "Deepak Yadav",
    phone: "+91 98334 11223",
    ward: "Ward 01",
    latitude: 12.9785,
    longitude: 77.5850,
    isAvailable: true,
    completedTasks: 29,
    avgResponseTimeMinutes: 22
  }
];

export const INITIAL_REPORTS: Report[] = [
  {
    id: "rep_01",
    citizenId: "user_citizen_01",
    citizenName: "Priya Sharma",
    imageUrl: "https://images.unsplash.com/photo-1532996122724-e3c354a0b15b?auto=format&fit=crop&w=600&q=80",
    category: WasteCategory.RECYCLABLE,
    description: "Plastic bottle heap and discarded cardboard boxes behind Metro Station entrance.",
    latitude: 12.9752,
    longitude: 77.6045,
    address: "MG Road Metro Station (Exit Gate 2)",
    ward: "Ward 04",
    priority: Priority.HIGH,
    status: ReportStatus.CLEANED_PENDING_CONFIRMATION,
    estimatedVolumeKg: 45,
    hazardRating: "LOW",
    aiTrustScore: 97,
    timestamp: new Date(Date.now() - 3600000 * 2).toISOString()
  },
  {
    id: "rep_02",
    citizenId: "user_citizen_01",
    citizenName: "Priya Sharma",
    imageUrl: "https://images.unsplash.com/photo-1611288875785-5a8db8d488e0?auto=format&fit=crop&w=600&q=80",
    category: WasteCategory.ORGANIC,
    description: "Overturned market organic compost bins and wet waste obstructing pedestrian walkway.",
    latitude: 12.9716,
    longitude: 77.6010,
    address: "Brigade Road Commercial Corner",
    ward: "Ward 04",
    priority: Priority.HIGH,
    status: ReportStatus.IN_PROGRESS,
    estimatedVolumeKg: 60,
    hazardRating: "LOW",
    aiTrustScore: 94,
    timestamp: new Date(Date.now() - 3600000 * 5).toISOString()
  },
  {
    id: "rep_03",
    citizenId: "user_citizen_02",
    citizenName: "Aarav Patel",
    imageUrl: "https://images.unsplash.com/photo-1595278069441-2cf29f8005a4?auto=format&fit=crop&w=600&q=80",
    category: WasteCategory.CONSTRUCTION,
    description: "Concrete rubble, bricks and tiling debris left at 12th Main Road curve.",
    latitude: 12.9790,
    longitude: 77.6400,
    address: "12th Main Road, Indiranagar",
    ward: "Ward 04",
    priority: Priority.MEDIUM,
    status: ReportStatus.RESOLVED,
    estimatedVolumeKg: 120,
    hazardRating: "LOW",
    aiTrustScore: 98,
    timestamp: new Date(Date.now() - 3600000 * 26).toISOString()
  }
];

export const INITIAL_TICKETS: Ticket[] = [
  {
    id: "ticket_01",
    reportId: "rep_01",
    workerId: "worker_01",
    workerName: "Rajesh Kumar",
    citizenName: "Priya Sharma",
    category: WasteCategory.RECYCLABLE,
    priority: Priority.HIGH,
    status: TicketStatus.COMPLETED,
    address: "MG Road Metro Station (Exit Gate 2)",
    ward: "Ward 04",
    latitude: 12.9752,
    longitude: 77.6045,
    distanceKm: 0.8,
    beforeImageUrl: "https://images.unsplash.com/photo-1532996122724-e3c354a0b15b?auto=format&fit=crop&w=600&q=80",
    afterImageUrl: "https://images.unsplash.com/photo-1584467735871-8e85353a8413?auto=format&fit=crop&w=600&q=80",
    createdAt: new Date(Date.now() - 3600000 * 2).toISOString(),
    updatedAt: new Date(Date.now() - 3600000 * 0.5).toISOString(),
    estimatedTimeMins: 20,
    verificationConfidence: 96
  },
  {
    id: "ticket_02",
    reportId: "rep_02",
    workerId: "worker_01",
    workerName: "Rajesh Kumar",
    citizenName: "Priya Sharma",
    category: WasteCategory.ORGANIC,
    priority: Priority.HIGH,
    status: TicketStatus.ARRIVED,
    address: "Brigade Road Commercial Corner",
    ward: "Ward 04",
    latitude: 12.9716,
    longitude: 77.6010,
    distanceKm: 0.4,
    beforeImageUrl: "https://images.unsplash.com/photo-1611288875785-5a8db8d488e0?auto=format&fit=crop&w=600&q=80",
    createdAt: new Date(Date.now() - 3600000 * 5).toISOString(),
    updatedAt: new Date(Date.now() - 3600000 * 0.2).toISOString(),
    estimatedTimeMins: 15,
    verificationConfidence: 94
  },
  {
    id: "ticket_03",
    reportId: "rep_03",
    workerId: "worker_02",
    workerName: "Suresh Gowda",
    citizenName: "Aarav Patel",
    category: WasteCategory.CONSTRUCTION,
    priority: Priority.MEDIUM,
    status: TicketStatus.VERIFIED,
    address: "12th Main Road, Indiranagar",
    ward: "Ward 04",
    latitude: 12.9790,
    longitude: 77.6400,
    distanceKm: 2.1,
    beforeImageUrl: "https://images.unsplash.com/photo-1595278069441-2cf29f8005a4?auto=format&fit=crop&w=600&q=80",
    afterImageUrl: "https://images.unsplash.com/photo-1584467735871-8e85353a8413?auto=format&fit=crop&w=600&q=80",
    createdAt: new Date(Date.now() - 3600000 * 26).toISOString(),
    updatedAt: new Date(Date.now() - 3600000 * 20).toISOString(),
    estimatedTimeMins: 45,
    verificationConfidence: 99
  }
];

export const INITIAL_REWARDS: Reward[] = [
  {
    id: "rew_01",
    title: "1-Month Unlimited Metro Smart Pass",
    description: "Unlimited rides on all metro lines. Sponsored by Metro Transit Corp for active eco-citizens.",
    partner: "Bangalore Metro Rail Corp (Namma Metro)",
    creditsCost: 650,
    category: "Public Transit",
    terms: "Valid for 30 calendar days from activation at any ticket station counter.",
    imageUrl: "https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?auto=format&fit=crop&w=400&q=80"
  },
  {
    id: "rew_02",
    title: "Zero-Waste Organic Grocery Basket",
    description: "₹500 value basket of farm-fresh organic produce packed in reusable jute bags.",
    partner: "FarmFresh Cooperative",
    creditsCost: 400,
    category: "Eco Goods",
    terms: "Redeemable in-store or online delivery on orders over ₹300.",
    imageUrl: "https://images.unsplash.com/photo-1542838132-92c53300491e?auto=format&fit=crop&w=400&q=80"
  },
  {
    id: "rew_03",
    title: "Municipal Property Tax 10% Rebate Voucher",
    description: "Direct tax credit deduction applied on your residential property tax assessment.",
    partner: "Municipal Revenue Department",
    creditsCost: 1200,
    category: "Civic Utilities",
    terms: "Applicable once per financial year per registered property PIN.",
    imageUrl: "https://images.unsplash.com/photo-1554224155-6726b3ff858f?auto=format&fit=crop&w=400&q=80"
  },
  {
    id: "rew_04",
    title: "Café Coffee & Pastry Zero-Waste Coupon",
    description: "Get a free artisanal beverage when you bring your own reusable mug.",
    partner: "Third Wave Coffee Roasters",
    creditsCost: 200,
    category: "Food & Beverage",
    terms: "Show QR code at cashier. One redemption per day.",
    imageUrl: "https://images.unsplash.com/photo-1501339847302-ac426a4a7cbb?auto=format&fit=crop&w=400&q=80"
  },
  {
    id: "rew_05",
    title: "Solar Rooftop Assessment & ₹1500 Rebate",
    description: "Certified green energy audit + installation discount voucher for residential homes.",
    partner: "CleanEnergy India",
    creditsCost: 850,
    category: "Clean Energy",
    terms: "Valid with any solar partner vendor listed on city energy portal.",
    imageUrl: "https://images.unsplash.com/photo-1509391365360-2e959784a276?auto=format&fit=crop&w=400&q=80"
  }
];

export const INITIAL_TRANSACTIONS: CreditTransaction[] = [
  {
    id: "tx_01",
    userId: "user_citizen_01",
    amount: 40,
    isPositive: true,
    reason: "Report AI Validated: MG Road Metro Station (#rep_01)",
    timestamp: new Date(Date.now() - 3600000 * 2).toISOString()
  },
  {
    id: "tx_02",
    userId: "user_citizen_01",
    amount: 35,
    isPositive: true,
    reason: "Report AI Validated: Brigade Road Corner (#rep_02)",
    timestamp: new Date(Date.now() - 3600000 * 5).toISOString()
  },
  {
    id: "tx_03",
    userId: "user_citizen_01",
    amount: 30,
    isPositive: true,
    reason: "Citizen Closed-Loop Verification Bonus (#ticket_03)",
    timestamp: new Date(Date.now() - 3600000 * 20).toISOString()
  },
  {
    id: "tx_04",
    userId: "user_citizen_01",
    amount: 200,
    isPositive: false,
    reason: "Redeemed: Café Coffee & Pastry Coupon",
    timestamp: new Date(Date.now() - 3600000 * 72).toISOString()
  }
];
