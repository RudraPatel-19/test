# CivicLoop - Autonomous Municipal Waste Operating System

> **Don't Just Report Waste. Close the Loop.**

CivicLoop is an autonomous smart city platform that bridges citizens, sanitation workers, and municipal authorities into a closed-loop waste resolution and civic credit economy.

## Core Features & Capabilities

### 1. 👥 Multi-Role Operating Environments
- **Citizen Portal**: Snap & geo-anchor waste reports, track real-time fleet dispatch, review post-cleanup photographic evidence to confirm site resolution, and earn redeemable Civic Credits.
- **Sanitation Worker Fleet Portal**: View assigned operational work orders with GPS turn-by-turn routes, update shift on-duty status, transition task milestones (En Route → Arrived → In Progress → Proof Capture), and submit after-cleanup verification images.
- **Municipal Command Center (Admin)**: Real-time SLA monitoring (94% target compliance), live GIS waste cluster map & radar, manual worker reassignment override, fleet management, rewards partner catalog configuration, and ward waste stream analytics.

### 2. 🤖 Gemini AI Visual Classification & Verification
- **Autonomous Waste Classifier**: Detects categories (`RECYCLABLE`, `ORGANIC`, `HAZARDOUS`, `CONSTRUCTION`, `MIXED`), calculates fraud prevention CivicTrust score, estimates volume (kg), and assigns SLA priority.
- **Closed-Loop Verification Engine**: Compares before and after site imagery to verify 100% waste clearance before releasing citizen confirmation rewards (+30 bonus credits).

### 3. 🪙 Civic Credit Economy & Rewards Marketplace
- **Earn**: +40 credits for AI-validated reports, +30 bonus credits for closed-loop citizen verification.
- **Spend (1 Credit = ₹1.00 Value)**: Unlimited Metro Smart Passes, farm-fresh organic grocery baskets, municipal property tax rebates, zero-waste café coupons, and solar energy audits.
- **Interactive QR Voucher Generator**: Generates verifiable alphanumeric and scannable QR voucher codes for cashier checkouts.

### 4. 🗺️ Smart City GIS Map & Radar
- Interactive radar map showing real-time GPS locations of sanitation vehicles, active incidents, cleaned sites, and recurring accumulation hotspots.

---

## Tech Stack

- **Frontend**: React 18, TypeScript, Tailwind CSS v4, Lucide React, Canvas Confetti, Motion
- **Backend & Middleware**: Express.js, Vite Dev Middleware, Google GenAI SDK (`@google/genai`)
- **Port**: Bound to host `0.0.0.0` and port `3000`
