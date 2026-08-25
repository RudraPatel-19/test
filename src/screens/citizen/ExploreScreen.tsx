import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { SmartCityMap } from "../../components/SmartCityMap";
import {
  MapPin,
  Compass,
  Recycle,
  Navigation,
  Sparkles,
  Search,
  Filter,
  Phone,
  Clock,
  ArrowRight,
  ChevronRight,
  Layers
} from "lucide-react";

interface CollectionPoint {
  id: string;
  name: string;
  category: "E-Waste" | "Compost / Organic" | "Recyclables" | "Hazardous" | "Universal Eco-Hub";
  address: string;
  distance: string;
  hours: string;
  acceptedItems: string[];
  contact: string;
  coordinates: { lat: number; lng: number };
}

const COLLECTION_POINTS: CollectionPoint[] = [
  {
    id: "cp-1",
    name: "Central Ward Eco-Hub",
    category: "Universal Eco-Hub",
    address: "42 MG Road, Metro Center, Ward 04",
    distance: "0.6 km away",
    hours: "Open 07:00 AM – 08:00 PM (Daily)",
    acceptedItems: ["Plastic Bottles", "Glass Jars", "Cardboard", "Batteries", "Old Cables"],
    contact: "+91 80 2234 5678",
    coordinates: { lat: 12.9716, lng: 77.5946 }
  },
  {
    id: "cp-2",
    name: "GreenWay Community Compost Center",
    category: "Compost / Organic",
    address: "15 Park Boulevard, Green Park, Ward 04",
    distance: "1.2 km away",
    hours: "Open 06:00 AM – 06:00 PM (Mon–Sat)",
    acceptedItems: ["Food Waste", "Vegetable Peels", "Garden Trimmings", "Dry Leaves"],
    contact: "+91 80 3345 6789",
    coordinates: { lat: 12.9752, lng: 77.6012 }
  },
  {
    id: "cp-3",
    name: "TechLoop E-Waste Disposal Vault",
    category: "E-Waste",
    address: "88 Cyber Square, Silicon Enclave",
    distance: "2.4 km away",
    hours: "Open 09:00 AM – 07:00 PM (Tue–Sun)",
    acceptedItems: ["Laptops", "Smartphones", "Lithium-Ion Batteries", "Printed Circuit Boards"],
    contact: "+91 80 4456 7890",
    coordinates: { lat: 12.9805, lng: 77.612 }
  },
  {
    id: "cp-4",
    name: "City Clean Material Recovery Facility (MRF)",
    category: "Recyclables",
    address: "Unit 4, Industrial Green Sector, Ward 04",
    distance: "3.1 km away",
    hours: "Open 24/7 Citizen Drop-off Bay",
    acceptedItems: ["Aluminum Cans", "Rigid HDPE Plastics", "Corrugated Boxes", "PET Flakes"],
    contact: "+91 80 5567 8901",
    coordinates: { lat: 12.968, lng: 77.618 }
  }
];

interface ExploreScreenProps {
  onNavigateToReport?: () => void;
}

export const ExploreScreen: React.FC<ExploreScreenProps> = ({ onNavigateToReport }) => {
  const { reports, tickets } = useCivicLoop();
  const [selectedCategory, setSelectedCategory] = useState<string>("ALL");
  const [searchQuery, setSearchQuery] = useState<string>("");
  const [activePoint, setActivePoint] = useState<CollectionPoint | null>(COLLECTION_POINTS[0]);

  const categories = ["ALL", "Universal Eco-Hub", "Compost / Organic", "E-Waste", "Recyclables"];

  const filteredPoints = COLLECTION_POINTS.filter((point) => {
    const matchesCat = selectedCategory === "ALL" || point.category === selectedCategory;
    const matchesSearch =
      point.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
      point.address.toLowerCase().includes(searchQuery.toLowerCase()) ||
      point.acceptedItems.some((item) => item.toLowerCase().includes(searchQuery.toLowerCase()));
    return matchesCat && matchesSearch;
  });

  return (
    <div className="space-y-6 pb-12 animate-in fade-in duration-200">
      {/* Header Banner */}
      <div className="bg-gradient-to-br from-[#1B4332] via-[#2D6A4F] to-[#143225] text-white rounded-3xl p-6 md:p-8 shadow-md border border-[#52B788]/30 relative overflow-hidden">
        <div className="relative z-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="space-y-2">
            <span className="px-3 py-1 rounded-full text-xs font-bold bg-[#D8F3DC]/20 text-[#D8F3DC] border border-[#52B788]/40 inline-flex items-center gap-1.5">
              <Compass className="w-3.5 h-3.5 text-[#86EFAC]" />
              Civic Infrastructure & Drop-off Points
            </span>
            <h1 className="text-2xl md:text-3xl font-extrabold tracking-tight">
              Explore Ward Recycling & Drop-Offs
            </h1>
            <p className="text-[#D8F3DC] text-sm max-w-xl">
              Locate authorized recycling hubs, specialized e-waste vaults, and community compost bins near you.
            </p>
          </div>

          <div className="bg-[#142D21]/90 backdrop-blur-md p-4 rounded-2xl border border-[#52B788]/40 text-center shrink-0">
            <div className="text-2xl font-black text-white">{COLLECTION_POINTS.length}</div>
            <div className="text-xs font-bold text-[#86EFAC] uppercase">Active Hubs Nearby</div>
          </div>
        </div>
      </div>

      {/* Map & Facility Overview */}
      <div className="bg-white rounded-2xl p-5 border border-[#E2ECE6] shadow-sm space-y-4">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-bold text-[#17211B] flex items-center gap-2">
            <MapPin className="w-5 h-5 text-[#166534]" />
            Live Map of Ward Facilities
          </h2>
          <span className="text-xs text-[#647067] font-medium">GPS Ward 04 Metro City</span>
        </div>

        <SmartCityMap reports={reports} tickets={tickets} height="300px" showLayerFilters={true} />
      </div>

      {/* Search & Filter Bar */}
      <div className="space-y-3">
        <div className="flex flex-col sm:flex-row gap-3">
          <div className="relative flex-1">
            <Search className="w-4 h-4 text-[#647067] absolute left-3.5 top-1/2 -translate-y-1/2" />
            <input
              type="text"
              placeholder="Search by facility name, item type (e.g. battery, plastic)..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="w-full pl-10 pr-4 py-2.5 rounded-xl bg-white border border-[#D9EADB] text-sm text-[#17211B] placeholder-[#647067] focus:outline-none focus:ring-2 focus:ring-[#166534]/30"
            />
          </div>
        </div>

        {/* Category Pills */}
        <div className="flex gap-2 overflow-x-auto pb-1 scrollbar-none">
          {categories.map((cat) => (
            <button
              key={cat}
              onClick={() => setSelectedCategory(cat)}
              className={`px-3.5 py-1.5 rounded-full text-xs font-bold whitespace-nowrap transition-all cursor-pointer ${
                selectedCategory === cat
                  ? "bg-[#166534] text-white shadow-sm"
                  : "bg-white text-[#647067] border border-[#D9EADB] hover:border-[#166534]/50"
              }`}
            >
              {cat}
            </button>
          ))}
        </div>
      </div>

      {/* Facility Cards Grid */}
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        {filteredPoints.map((point) => (
          <div
            key={point.id}
            onClick={() => setActivePoint(point)}
            className={`p-5 rounded-2xl bg-white border transition-all cursor-pointer shadow-sm hover:shadow-md space-y-4 ${
              activePoint?.id === point.id
                ? "border-[#166534] ring-2 ring-[#166534]/15"
                : "border-[#D9EADB]"
            }`}
          >
            <div className="flex items-start justify-between gap-3">
              <div className="space-y-1">
                <span className="px-2.5 py-0.5 rounded-full text-[11px] font-bold bg-[#E8F8EE] text-[#166534] inline-block">
                  {point.category}
                </span>
                <h3 className="font-bold text-base text-[#17211B]">{point.name}</h3>
                <p className="text-xs text-[#647067] flex items-center gap-1">
                  <MapPin className="w-3.5 h-3.5 text-[#166534] shrink-0" />
                  {point.address}
                </p>
              </div>

              <div className="text-right shrink-0">
                <span className="text-xs font-extrabold text-[#166534] bg-[#E8F8EE] px-2.5 py-1 rounded-lg">
                  {point.distance}
                </span>
              </div>
            </div>

            <div className="space-y-2 pt-1 border-t border-[#F1F5F2]">
              <div className="flex items-center gap-1.5 text-xs text-[#647067]">
                <Clock className="w-3.5 h-3.5 text-[#166534]" />
                <span>{point.hours}</span>
              </div>
              <div className="flex items-center gap-1.5 text-xs text-[#647067]">
                <Phone className="w-3.5 h-3.5 text-[#166534]" />
                <span>{point.contact}</span>
              </div>
            </div>

            <div>
              <div className="text-[11px] font-bold text-[#17211B] mb-1.5">Accepted Waste:</div>
              <div className="flex flex-wrap gap-1.5">
                {point.acceptedItems.map((item) => (
                  <span
                    key={item}
                    className="px-2 py-0.5 rounded-md bg-[#F4F9F5] text-[#166534] text-[11px] font-medium border border-[#CCE4D3]"
                  >
                    {item}
                  </span>
                ))}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
};
