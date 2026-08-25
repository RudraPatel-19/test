import React, { useState } from "react";
import { useCivicLoop } from "../../context/CivicLoopContext";
import { Role } from "../../types";
import {
  Recycle,
  User,
  Truck,
  ShieldCheck,
  X,
  ArrowRight,
  Sparkles,
  Lock,
  Mail
} from "lucide-react";

interface LoginViewProps {
  isOpen: boolean;
  onClose: () => void;
}

export const LoginView: React.FC<LoginViewProps> = ({ isOpen, onClose }) => {
  const { loginUser, switchRole, users } = useCivicLoop();
  const [selectedRole, setSelectedRole] = useState<Role>(Role.CITIZEN);
  const [email, setEmail] = useState<string>("priya.sharma@civicloop.org");
  const [password, setPassword] = useState<string>("password123");

  if (!isOpen) return null;

  const handleQuickLogin = (role: Role, userEmail: string) => {
    loginUser(userEmail, role);
    switchRole(role);
    onClose();
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    loginUser(email, selectedRole);
    switchRole(selectedRole);
    onClose();
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/60 backdrop-blur-xs overflow-y-auto">
      <div
        id="login-modal"
        className="relative w-full max-w-md bg-white rounded-3xl shadow-2xl border border-[#E2ECE6] overflow-hidden my-8 animate-in fade-in zoom-in-95 duration-200"
      >
        {/* Header */}
        <div className="bg-[#1B4332] text-white p-6 text-center relative">
          <button
            onClick={onClose}
            className="absolute top-4 right-4 w-8 h-8 rounded-full bg-white/10 hover:bg-white/20 text-white flex items-center justify-center transition-colors cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>

          <div className="w-12 h-12 rounded-2xl bg-[#2D6A4F] border border-[#52B788]/40 flex items-center justify-center mx-auto mb-3 shadow-inner">
            <Recycle className="w-6 h-6 text-[#D8F3DC]" />
          </div>

          <h2 className="text-xl font-black">CivicLoop Access Portal</h2>
          <p className="text-xs text-[#B7E4C7] mt-1">
            Choose your role or test 1-click verified profiles
          </p>
        </div>

        <div className="p-6 space-y-5">
          {/* Quick 1-Click Demo Profiles */}
          <div className="space-y-2.5">
            <label className="text-[11px] font-bold text-[#52796F] uppercase tracking-wider block">
              1-Click Demo Personas
            </label>

            <div className="space-y-2">
              <button
                type="button"
                onClick={() => handleQuickLogin(Role.CITIZEN, "priya.sharma@civicloop.org")}
                className="w-full p-3 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] hover:border-[#2D6A4F] text-left flex items-center justify-between transition-all group cursor-pointer"
              >
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded-xl bg-[#2D6A4F] text-white flex items-center justify-center font-bold text-xs">
                    <User className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="text-xs font-bold text-[#1B4332] group-hover:text-[#2D6A4F]">
                      Priya Sharma (Citizen)
                    </h4>
                    <p className="text-[11px] text-[#52796F]">
                      1450 Credits • Ward 04 Eco Champion
                    </p>
                  </div>
                </div>
                <ArrowRight className="w-4 h-4 text-[#52796F] group-hover:text-[#2D6A4F]" />
              </button>

              <button
                type="button"
                onClick={() => handleQuickLogin(Role.WORKER, "rajesh.worker@civicloop.gov")}
                className="w-full p-3 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] hover:border-[#2D6A4F] text-left flex items-center justify-between transition-all group cursor-pointer"
              >
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded-xl bg-[#1B4332] text-[#86EFAC] flex items-center justify-center font-bold text-xs">
                    <Truck className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="text-xs font-bold text-[#1B4332] group-hover:text-[#2D6A4F]">
                      Rajesh Kumar (Sanitation Fleet)
                    </h4>
                    <p className="text-[11px] text-[#52796F]">
                      Ward 04 Unit • 42 Tasks Completed
                    </p>
                  </div>
                </div>
                <ArrowRight className="w-4 h-4 text-[#52796F] group-hover:text-[#2D6A4F]" />
              </button>

              <button
                type="button"
                onClick={() => handleQuickLogin(Role.ADMIN, "commissioner@metrocity.gov")}
                className="w-full p-3 rounded-2xl bg-[#F7FAF8] border border-[#E2ECE6] hover:border-[#2D6A4F] text-left flex items-center justify-between transition-all group cursor-pointer"
              >
                <div className="flex items-center gap-3">
                  <div className="w-9 h-9 rounded-xl bg-amber-600 text-white flex items-center justify-center font-bold text-xs">
                    <ShieldCheck className="w-4 h-4" />
                  </div>
                  <div>
                    <h4 className="text-xs font-bold text-[#1B4332] group-hover:text-[#2D6A4F]">
                      Commissioner Mehta (Municipal Admin)
                    </h4>
                    <p className="text-[11px] text-[#52796F]">
                      Full City SLA Command Center
                    </p>
                  </div>
                </div>
                <ArrowRight className="w-4 h-4 text-[#52796F] group-hover:text-[#2D6A4F]" />
              </button>
            </div>
          </div>

          <div className="relative flex items-center justify-center">
            <div className="border-t border-[#E2ECE6] w-full" />
            <span className="bg-white px-3 text-[10px] font-bold text-[#52796F] uppercase absolute">
              Or Sign In
            </span>
          </div>

          {/* Standard Form */}
          <form onSubmit={handleSubmit} className="space-y-3.5">
            <div className="space-y-1">
              <label className="text-xs font-bold text-[#1B4332]">Email Address</label>
              <div className="relative">
                <Mail className="w-4 h-4 text-gray-400 absolute left-3 top-3" />
                <input
                  type="email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  className="w-full pl-9 pr-3.5 py-2.5 rounded-xl border border-[#D8E5DD] text-xs text-[#1B4332] outline-none focus:border-[#2D6A4F]"
                />
              </div>
            </div>

            <div className="space-y-1">
              <label className="text-xs font-bold text-[#1B4332]">Role Classification</label>
              <select
                value={selectedRole}
                onChange={(e) => setSelectedRole(e.target.value as Role)}
                className="w-full px-3.5 py-2.5 rounded-xl border border-[#D8E5DD] text-xs text-[#1B4332] outline-none focus:border-[#2D6A4F] bg-white"
              >
                <option value={Role.CITIZEN}>Citizen (Eco Credits & Reports)</option>
                <option value={Role.WORKER}>Sanitation Worker (Task Execution)</option>
                <option value={Role.ADMIN}>Municipal Admin (City SLA Command)</option>
              </select>
            </div>

            <button
              type="submit"
              className="w-full py-3 rounded-xl bg-[#1B4332] hover:bg-[#2D6A4F] text-white font-black text-xs shadow-md transition-all cursor-pointer mt-2"
            >
              Sign In to CivicLoop
            </button>
          </form>
        </div>
      </div>
    </div>
  );
};
