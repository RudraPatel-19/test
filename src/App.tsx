import React, { useState } from "react";
import { CivicLoopProvider, useCivicLoop } from "./context/CivicLoopContext";
import { Role } from "./types";
import { Navbar } from "./components/Navbar";
import { CitizenHomeDashboard } from "./screens/citizen/CitizenHomeDashboard";
import { CitizenDashboard } from "./screens/citizen/CitizenDashboard";
import { CreateReportModal } from "./screens/citizen/CreateReportModal";
import { LiveTrackingView } from "./screens/citizen/LiveTrackingView";
import { VerificationReviewModal } from "./screens/citizen/VerificationReviewModal";
import { CivicWalletView } from "./screens/citizen/CivicWalletView";
import { LeaderboardView } from "./screens/citizen/LeaderboardView";
import { ExploreScreen } from "./screens/citizen/ExploreScreen";
import { MyReportsView } from "./screens/citizen/MyReportsView";
import { ClassifyWasteView } from "./screens/citizen/ClassifyWasteView";
import { ReportConfirmationModal } from "./screens/citizen/ReportConfirmationModal";
import { WorkerDashboard } from "./screens/worker/WorkerDashboard";
import { AdminDashboard } from "./screens/admin/AdminDashboard";
import { LoginView } from "./screens/auth/LoginView";
import { SplashScreen } from "./screens/splash/SplashScreen";
import { OnboardingScreen } from "./screens/onboarding/OnboardingScreen";
import { SignInScreen } from "./screens/auth/SignInScreen";
import { CreateAccountScreen } from "./screens/auth/CreateAccountScreen";
import { ForgotPasswordScreen } from "./screens/auth/ForgotPasswordScreen";
import { localAuthService, LocalUser } from "./screens/auth/localAuthService";
import {
  Home,
  MapPin,
  Compass,
  History,
  User,
  FolderOpen,
  Camera,
  Truck,
  ShieldCheck
} from "lucide-react";

type AuthRoute = "signin" | "create_account" | "forgot_password" | null;

const MainApp: React.FC = () => {
  const { currentUser, tickets, setAuthenticatedUser, logout } = useCivicLoop();
  const [showSplash, setShowSplash] = useState<boolean>(true);
  const [showOnboarding, setShowOnboarding] = useState<boolean>(() => {
    return localStorage.getItem("civicloop_onboarding_completed") !== "true";
  });
  
  // Session & Auth State
  const [session, setSession] = useState<{ isLoggedIn: boolean; user: LocalUser | null }>(() => {
    return localAuthService.getSession();
  });
  const [authRoute, setAuthRoute] = useState<AuthRoute>(() => {
    const sess = localAuthService.getSession();
    return sess.isLoggedIn ? null : "signin";
  });

  const [currentView, setCurrentView] = useState<string>("dashboard");
  const [activeTrackingTicketId, setActiveTrackingTicketId] = useState<string>("");
  const [isReportModalOpen, setIsReportModalOpen] = useState<boolean>(false);
  const [confirmationReportId, setConfirmationReportId] = useState<string | null>(null);
  const [verificationTicketId, setVerificationTicketId] = useState<string | null>(null);
  const [isLoginModalOpen, setIsLoginModalOpen] = useState<boolean>(false);

  const handleNavigate = (view: string, id?: string) => {
    if (id) setActiveTrackingTicketId(id);
    setCurrentView(view);
  };

  const handleOpenVerification = (ticketId: string) => {
    setVerificationTicketId(ticketId);
  };

  const handleAuthSuccess = (user: LocalUser) => {
    setSession({ isLoggedIn: true, user });
    setAuthRoute(null);
    setAuthenticatedUser({
      id: user.id,
      name: user.name,
      email: user.identifier,
      role: user.role === "ADMIN" ? Role.ADMIN : user.role === "COLLECTOR" ? Role.WORKER : Role.CITIZEN,
      credits: 500,
      impactScore: 100,
      assignedWard: "Ward 04"
    });
  };

  const handleSignOut = () => {
    localAuthService.logout();
    logout();
    setSession({ isLoggedIn: false, user: null });
    setAuthRoute("signin");
  };

  return (
    <div className="min-h-screen bg-[#F7FAF8] flex flex-col relative">
      {/* Phase 1: Native Splash Screen */}
      {showSplash && (
        <SplashScreen
          onFinish={() => {
            setShowSplash(false);
          }}
          durationMs={2100}
        />
      )}

      {/* Phase 2: Premium Onboarding Flow */}
      {!showSplash && showOnboarding && (
        <OnboardingScreen
          onFinish={() => {
            localStorage.setItem("civicloop_onboarding_completed", "true");
            setShowOnboarding(false);
            if (!session.isLoggedIn) {
              setAuthRoute("signin");
            }
          }}
        />
      )}

      {/* Phase 3: Premium Native Sign In, Create Account & Forgot Password */}
      {!showSplash && !showOnboarding && !session.isLoggedIn && (
        <>
          {authRoute === "signin" && (
            <SignInScreen
              onSignInSuccess={handleAuthSuccess}
              onNavigateToCreateAccount={() => setAuthRoute("create_account")}
              onNavigateToForgotPassword={() => setAuthRoute("forgot_password")}
            />
          )}

          {authRoute === "create_account" && (
            <CreateAccountScreen
              onAccountCreated={handleAuthSuccess}
              onNavigateToSignIn={() => setAuthRoute("signin")}
            />
          )}

          {authRoute === "forgot_password" && (
            <ForgotPasswordScreen
              onNavigateToSignIn={() => setAuthRoute("signin")}
              onResetSuccess={() => setAuthRoute("signin")}
            />
          )}
        </>
      )}

      {/* Authenticated Application (Home Destination) */}
      {!showSplash && !showOnboarding && session.isLoggedIn && (
        <>
          {/* Top Main Navigation */}
          <Navbar
            currentView={currentView}
            onNavigate={handleNavigate}
            onOpenLogin={() => setIsLoginModalOpen(true)}
            onReplaySplash={() => setShowSplash(true)}
            onReplayOnboarding={() => setShowOnboarding(true)}
            onSignOut={handleSignOut}
          />

          {/* Main Container */}
          <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 pt-6 pb-20 md:pb-8">
            {/* Role: CITIZEN */}
            {currentUser.role === Role.CITIZEN && (
              <>
                {currentView === "dashboard" && (
                  <CitizenHomeDashboard
                    onOpenReportModal={() => setIsReportModalOpen(true)}
                    onNavigate={handleNavigate}
                    onOpenVerification={handleOpenVerification}
                  />
                )}

                {currentView === "classify" && (
                  <ClassifyWasteView
                    onBack={() => setCurrentView("dashboard")}
                    onNavigateToExplore={(category) => {
                      setCurrentView("leaderboard");
                    }}
                  />
                )}

                {currentView === "tracking" && (
                  <LiveTrackingView
                    ticketId={activeTrackingTicketId || tickets[0]?.id || ""}
                    onBack={() => setCurrentView("dashboard")}
                    onOpenVerification={handleOpenVerification}
                  />
                )}

                {currentView === "wallet" && <CivicWalletView />}

                {currentView === "explore" && (
                  <ExploreScreen onNavigateToReport={() => setIsReportModalOpen(true)} />
                )}

                {currentView === "leaderboard" && <LeaderboardView />}

                {currentView === "my_reports" && (
                  <MyReportsView
                    onOpenReportModal={() => setIsReportModalOpen(true)}
                    onNavigateTracking={(id) => handleNavigate("tracking", id)}
                    onOpenVerification={handleOpenVerification}
                  />
                )}
              </>
            )}

            {/* Role: WORKER */}
            {currentUser.role === Role.WORKER && <WorkerDashboard />}

            {/* Role: ADMIN */}
            {currentUser.role === Role.ADMIN && <AdminDashboard />}
          </main>
        </>
      )}

      {/* Phase 5: CivicBottomNavigation 5-Tab Bar (Home, Report, Explore, Activity, Profile) */}
      {currentUser.role === Role.CITIZEN && session.isLoggedIn && (
        <div className="md:hidden fixed bottom-0 left-0 right-0 z-30 bg-white border-t border-[#E2ECE6] px-2 py-1.5 flex items-center justify-around shadow-[0_-2px_10px_rgba(0,0,0,0.04)]">
          {/* 1. Home */}
          <button
            id="tab-home"
            onClick={() => setCurrentView("dashboard")}
            className={`flex flex-col items-center py-1 px-3 rounded-xl transition-colors ${
              currentView === "dashboard"
                ? "text-[#166534] bg-[#E8F5E9] font-bold"
                : "text-[#647067] hover:text-[#17211B] font-medium"
            }`}
          >
            <Home className="w-5 h-5" />
            <span className="text-[11px] mt-0.5">Home</span>
          </button>

          {/* 2. Report */}
          <button
            id="tab-report"
            onClick={() => setIsReportModalOpen(true)}
            className={`flex flex-col items-center py-1 px-3 rounded-xl transition-colors ${
              isReportModalOpen
                ? "text-[#166534] bg-[#E8F5E9] font-bold"
                : "text-[#647067] hover:text-[#17211B] font-medium"
            }`}
          >
            <MapPin className="w-5 h-5" />
            <span className="text-[11px] mt-0.5">Report</span>
          </button>

          {/* 3. Explore */}
          <button
            id="tab-explore"
            onClick={() => setCurrentView("explore")}
            className={`flex flex-col items-center py-1 px-3 rounded-xl transition-colors ${
              currentView === "explore"
                ? "text-[#166534] bg-[#E8F5E9] font-bold"
                : "text-[#647067] hover:text-[#17211B] font-medium"
            }`}
          >
            <Compass className="w-5 h-5" />
            <span className="text-[11px] mt-0.5">Explore</span>
          </button>

          {/* 4. Activity */}
          <button
            id="tab-activity"
            onClick={() => setCurrentView("my_reports")}
            className={`flex flex-col items-center py-1 px-3 rounded-xl transition-colors ${
              currentView === "my_reports"
                ? "text-[#166534] bg-[#E8F5E9] font-bold"
                : "text-[#647067] hover:text-[#17211B] font-medium"
            }`}
          >
            <History className="w-5 h-5" />
            <span className="text-[11px] mt-0.5">Activity</span>
          </button>

          {/* 5. Profile */}
          <button
            id="tab-profile"
            onClick={() => setCurrentView("wallet")}
            className={`flex flex-col items-center py-1 px-3 rounded-xl transition-colors ${
              currentView === "wallet"
                ? "text-[#166534] bg-[#E8F5E9] font-bold"
                : "text-[#647067] hover:text-[#17211B] font-medium"
            }`}
          >
            <User className="w-5 h-5" />
            <span className="text-[11px] mt-0.5">Profile</span>
          </button>
        </div>
      )}

      {/* Modals */}
      <CreateReportModal
        isOpen={isReportModalOpen}
        onClose={() => setIsReportModalOpen(false)}
        onSuccess={(reportId) => {
          setIsReportModalOpen(false);
          setConfirmationReportId(reportId);
        }}
      />

      <ReportConfirmationModal
        isOpen={!!confirmationReportId}
        reportId={confirmationReportId}
        onClose={() => setConfirmationReportId(null)}
        onViewReport={(reportId) => {
          setConfirmationReportId(null);
          const matchingTicket = tickets.find((t) => t.reportId === reportId);
          if (matchingTicket) {
            handleNavigate("tracking", matchingTicket.id);
          } else {
            handleNavigate("my_reports");
          }
        }}
        onViewOfflineReports={() => {
          setConfirmationReportId(null);
          handleNavigate("my_reports");
        }}
        onBackToHome={() => {
          setConfirmationReportId(null);
          handleNavigate("dashboard");
        }}
      />

      <VerificationReviewModal
        isOpen={!!verificationTicketId}
        ticketId={verificationTicketId}
        onClose={() => setVerificationTicketId(null)}
        onSuccess={() => {
          // Success toast / callback
        }}
      />

      <LoginView
        isOpen={isLoginModalOpen}
        onClose={() => setIsLoginModalOpen(false)}
      />
    </div>
  );
};

export const App: React.FC = () => {
  return (
    <CivicLoopProvider>
      <MainApp />
    </CivicLoopProvider>
  );
};

export default App;
