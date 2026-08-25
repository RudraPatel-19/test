import React, { useState } from 'react';
import { Eye, EyeOff, Lock, Mail, Phone, ArrowRight, AlertCircle } from 'lucide-react';
import { localAuthService, LocalUser } from './localAuthService';
import { CivicLoopLogo } from '../../components/CivicLoopLogo';

interface SignInScreenProps {
  onSignInSuccess: (user: LocalUser) => void;
  onNavigateToCreateAccount: () => void;
  onNavigateToForgotPassword: () => void;
}

export const SignInScreen: React.FC<SignInScreenProps> = ({
  onSignInSuccess,
  onNavigateToCreateAccount,
  onNavigateToForgotPassword
}) => {
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const [identifierError, setIdentifierError] = useState<string | null>(null);
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [authError, setAuthError] = useState<string | null>(null);

  const validate = () => {
    let isValid = true;
    const cleanId = identifier.trim();

    if (!cleanId) {
      setIdentifierError('Please enter your email or mobile number.');
      isValid = false;
    } else {
      const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
      const phoneRegex = /^[+]?[0-9]{10,13}$/;
      if (!emailRegex.test(cleanId) && !phoneRegex.test(cleanId)) {
        setIdentifierError('Enter a valid email or 10-digit mobile number.');
        isValid = false;
      } else {
        setIdentifierError(null);
      }
    }

    if (!password) {
      setPasswordError('Password cannot be empty.');
      isValid = false;
    } else {
      setPasswordError(null);
    }

    return isValid;
  };

  const handleSignIn = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    setAuthError(null);

    if (!validate() || isLoading) return;

    setIsLoading(true);
    try {
      const result = await localAuthService.login(identifier, password);
      if (result.success && result.user) {
        onSignInSuccess(result.user);
      } else {
        setAuthError(result.error || 'Authentication failed.');
      }
    } catch (err) {
      setAuthError('An unexpected error occurred during local authentication.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div id="screen-sign-in" className="min-h-screen bg-[#F7F9F7] flex flex-col justify-between p-6 sm:p-10 font-sans">
      <div className="max-w-md w-full mx-auto my-auto py-6">
        {/* Emblem & Official Brand */}
        <div className="flex flex-col items-center justify-center mb-6">
          <div className="p-3 bg-white rounded-3xl shadow-sm border border-[#E2ECE6] mb-3">
            <CivicLoopLogo size={76} variant="emblem" />
          </div>
          <div className="flex items-baseline tracking-tight font-extrabold text-2xl">
            <span className="text-[#0D3823]">Civic</span>
            <span className="text-[#22C55E]">Loop</span>
          </div>
          <div className="w-12 h-1 rounded-full bg-[#E2ECE6] overflow-hidden my-2">
            <div className="w-1/2 h-full bg-[#22C55E] rounded-full" />
          </div>
        </div>

        {/* Heading */}
        <div className="text-center mb-6">
          <h1 className="text-2xl sm:text-3xl font-extrabold text-[#17211B] tracking-tight">
            Welcome back!
          </h1>
          <p className="text-xs sm:text-sm text-[#647067] mt-1 font-medium">
            Sign in to continue your closed-loop community journey.
          </p>
        </div>

        {/* Global Auth Error */}
        {authError && (
          <div className="mb-5 p-3.5 bg-red-50 border border-red-200 rounded-xl flex items-start gap-2.5 text-red-700 text-sm animate-shake">
            <AlertCircle className="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
            <span className="font-medium leading-tight">{authError}</span>
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleSignIn} className="space-y-4">
          <div>
            <label className="block text-sm font-semibold text-[#17211B] mb-1.5">
              Email or mobile number
            </label>
            <div className="relative">
              <input
                id="input-signin-identifier"
                type="text"
                value={identifier}
                onChange={(e) => {
                  setIdentifier(e.target.value);
                  if (identifierError) setIdentifierError(null);
                  if (authError) setAuthError(null);
                }}
                placeholder="Enter your email or mobile number"
                className={`w-full px-4 py-3.5 rounded-xl bg-white border ${
                  identifierError ? 'border-red-500 focus:ring-red-400' : 'border-[#E2ECE6] focus:border-[#166534] focus:ring-[#166534]/20'
                } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 transition-all`}
              />
            </div>
            {identifierError && (
              <p className="text-xs text-red-600 font-medium mt-1.5 ml-1">{identifierError}</p>
            )}
          </div>

          <div>
            <label className="block text-sm font-semibold text-[#17211B] mb-1.5">
              Password
            </label>
            <div className="relative">
              <input
                id="input-signin-password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  if (passwordError) setPasswordError(null);
                  if (authError) setAuthError(null);
                }}
                placeholder="Enter your password"
                className={`w-full px-4 py-3.5 pr-12 rounded-xl bg-white border ${
                  passwordError ? 'border-red-500 focus:ring-red-400' : 'border-[#E2ECE6] focus:border-[#166534] focus:ring-[#166534]/20'
                } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 transition-all`}
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3.5 top-1/2 -translate-y-1/2 text-[#647067] hover:text-[#17211B] p-1 rounded-lg transition-colors"
                aria-label={showPassword ? 'Hide password' : 'Show password'}
              >
                {showPassword ? <EyeOff className="w-5 h-5" /> : <Eye className="w-5 h-5" />}
              </button>
            </div>
            {passwordError && (
              <p className="text-xs text-red-600 font-medium mt-1.5 ml-1">{passwordError}</p>
            )}
          </div>

          {/* Forgot Password */}
          <div className="flex justify-end pt-1">
            <button
              id="btn-forgot-password"
              type="button"
              onClick={onNavigateToForgotPassword}
              className="text-xs font-semibold text-[#166534] hover:text-[#22C55E] transition-colors py-1"
            >
              Forgot password?
            </button>
          </div>

          {/* Sign In CTA */}
          <button
            id="btn-signin-submit"
            type="submit"
            disabled={isLoading}
            className="w-full mt-4 py-3.5 px-6 rounded-2xl bg-[#166534] hover:bg-[#14532D] active:scale-[0.99] text-white font-bold text-base shadow-md shadow-[#166534]/20 transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-70 disabled:cursor-not-allowed"
          >
            {isLoading ? (
              <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
            ) : (
              <>
                <span>Sign In</span>
                <ArrowRight className="w-4 h-4" />
              </>
            )}
          </button>
        </form>

        {/* Demo Fast Account Helpers */}
        <div className="mt-8 pt-6 border-t border-[#E2ECE6]/80 text-center">
          <p className="text-xs text-[#647067] mb-2 font-medium">Quick Prototype Hint:</p>
          <div className="text-[11px] bg-[#E8F5E9] text-[#166534] p-2.5 rounded-xl inline-block border border-[#C8E6C9]">
            💡 New? Tap <strong>Create Account</strong> below or use your custom credentials.
          </div>
        </div>
      </div>

      {/* Footer link */}
      <div className="text-center py-4">
        <p className="text-sm text-[#647067]">
          Don't have an account?{' '}
          <button
            id="btn-goto-create-account"
            type="button"
            onClick={onNavigateToCreateAccount}
            className="text-[#166534] font-bold hover:underline transition-all"
          >
            Create Account
          </button>
        </p>
      </div>
    </div>
  );
};
