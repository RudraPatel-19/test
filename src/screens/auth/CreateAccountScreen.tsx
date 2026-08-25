import React, { useState } from 'react';
import { Eye, EyeOff, ArrowLeft, ArrowRight, AlertCircle, Sparkles, CheckCircle2 } from 'lucide-react';
import { localAuthService, LocalUser } from './localAuthService';
import { CivicLoopLogo } from '../../components/CivicLoopLogo';

interface CreateAccountScreenProps {
  onAccountCreated: (user: LocalUser) => void;
  onNavigateToSignIn: () => void;
}

export const CreateAccountScreen: React.FC<CreateAccountScreenProps> = ({
  onAccountCreated,
  onNavigateToSignIn
}) => {
  const [fullName, setFullName] = useState('');
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const [fullNameError, setFullNameError] = useState<string | null>(null);
  const [identifierError, setIdentifierError] = useState<string | null>(null);
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [confirmPasswordError, setConfirmPasswordError] = useState<string | null>(null);
  const [authError, setAuthError] = useState<string | null>(null);

  const validate = () => {
    let isValid = true;
    const cleanName = fullName.trim();
    const cleanId = identifier.trim();

    if (!cleanName) {
      setFullNameError('Full name is required.');
      isValid = false;
    } else {
      setFullNameError(null);
    }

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

    if (password.length < 8) {
      setPasswordError('Password must be at least 8 characters.');
      isValid = false;
    } else {
      setPasswordError(null);
    }

    if (password !== confirmPassword) {
      setConfirmPasswordError('Passwords do not match.');
      isValid = false;
    } else {
      setConfirmPasswordError(null);
    }

    return isValid;
  };

  const handleRegister = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    setAuthError(null);

    if (!validate() || isLoading) return;

    setIsLoading(true);
    try {
      const result = await localAuthService.register(fullName, identifier, password);
      if (result.success && result.user) {
        onAccountCreated(result.user);
      } else {
        setAuthError(result.error || 'Failed to create account.');
      }
    } catch (err) {
      setAuthError('An error occurred during account registration.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div id="screen-create-account" className="min-h-screen bg-[#F7F9F7] flex flex-col justify-between p-6 sm:p-10 font-sans">
      <div className="max-w-md w-full mx-auto my-auto py-4">
        {/* Top Back Nav */}
        <div className="flex items-center justify-between mb-4">
          <button
            id="btn-create-back"
            type="button"
            onClick={onNavigateToSignIn}
            className="w-10 h-10 rounded-full bg-white border border-[#E2ECE6] flex items-center justify-center text-[#17211B] hover:bg-slate-50 transition-colors shadow-sm"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div className="flex items-center gap-1.5 text-xs font-semibold text-[#166534] bg-[#E8F5E9] px-3 py-1 rounded-full border border-[#C8E6C9]">
            <Sparkles className="w-3.5 h-3.5" />
            <span>Local Database</span>
          </div>
        </div>

        {/* Heading & Logo */}
        <div className="flex flex-col items-center text-center mb-6">
          <div className="p-2.5 bg-white rounded-2xl shadow-sm border border-[#E2ECE6] mb-3">
            <CivicLoopLogo size={54} variant="emblem" />
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-[#17211B] tracking-tight">
            Create Account
          </h1>
          <p className="text-xs sm:text-sm text-[#647067] mt-1 font-medium">
            Join CivicLoop and make your community cleaner.
          </p>
        </div>

        {/* Global Auth Error */}
        {authError && (
          <div className="mb-4 p-3.5 bg-red-50 border border-red-200 rounded-xl flex items-start gap-2.5 text-red-700 text-sm">
            <AlertCircle className="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
            <span className="font-medium leading-tight">{authError}</span>
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleRegister} className="space-y-3.5">
          <div>
            <label className="block text-xs font-semibold text-[#17211B] mb-1">
              Full name
            </label>
            <input
              id="input-create-fullname"
              type="text"
              value={fullName}
              onChange={(e) => {
                setFullName(e.target.value);
                if (fullNameError) setFullNameError(null);
                if (authError) setAuthError(null);
              }}
              placeholder="e.g. Maya Chen"
              className={`w-full px-4 py-3 rounded-xl bg-white border ${
                fullNameError ? 'border-red-500' : 'border-[#E2ECE6] focus:border-[#166534]'
              } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 focus:ring-[#166534]/20 transition-all`}
            />
            {fullNameError && (
              <p className="text-xs text-red-600 font-medium mt-1 ml-1">{fullNameError}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-[#17211B] mb-1">
              Email or mobile number
            </label>
            <input
              id="input-create-identifier"
              type="text"
              value={identifier}
              onChange={(e) => {
                setIdentifier(e.target.value);
                if (identifierError) setIdentifierError(null);
                if (authError) setAuthError(null);
              }}
              placeholder="Enter email or mobile number"
              className={`w-full px-4 py-3 rounded-xl bg-white border ${
                identifierError ? 'border-red-500' : 'border-[#E2ECE6] focus:border-[#166534]'
              } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 focus:ring-[#166534]/20 transition-all`}
            />
            {identifierError && (
              <p className="text-xs text-red-600 font-medium mt-1 ml-1">{identifierError}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-[#17211B] mb-1">
              Password (min. 8 characters)
            </label>
            <div className="relative">
              <input
                id="input-create-password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(e) => {
                  setPassword(e.target.value);
                  if (passwordError) setPasswordError(null);
                  if (authError) setAuthError(null);
                }}
                placeholder="Create a strong password"
                className={`w-full px-4 py-3 pr-12 rounded-xl bg-white border ${
                  passwordError ? 'border-red-500' : 'border-[#E2ECE6] focus:border-[#166534]'
                } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 focus:ring-[#166534]/20 transition-all`}
              />
              <button
                type="button"
                onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3.5 top-1/2 -translate-y-1/2 text-[#647067] hover:text-[#17211B] p-1"
              >
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {passwordError && (
              <p className="text-xs text-red-600 font-medium mt-1 ml-1">{passwordError}</p>
            )}
          </div>

          <div>
            <label className="block text-xs font-semibold text-[#17211B] mb-1">
              Confirm password
            </label>
            <div className="relative">
              <input
                id="input-create-confirm-password"
                type={showConfirmPassword ? 'text' : 'password'}
                value={confirmPassword}
                onChange={(e) => {
                  setConfirmPassword(e.target.value);
                  if (confirmPasswordError) setConfirmPasswordError(null);
                  if (authError) setAuthError(null);
                }}
                placeholder="Confirm your password"
                className={`w-full px-4 py-3 pr-12 rounded-xl bg-white border ${
                  confirmPasswordError ? 'border-red-500' : 'border-[#E2ECE6] focus:border-[#166534]'
                } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 focus:ring-[#166534]/20 transition-all`}
              />
              <button
                type="button"
                onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                className="absolute right-3.5 top-1/2 -translate-y-1/2 text-[#647067] hover:text-[#17211B] p-1"
              >
                {showConfirmPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {confirmPasswordError && (
              <p className="text-xs text-red-600 font-medium mt-1 ml-1">{confirmPasswordError}</p>
            )}
          </div>

          {/* CTA */}
          <button
            id="btn-create-submit"
            type="submit"
            disabled={isLoading}
            className="w-full mt-5 py-3.5 px-6 rounded-2xl bg-[#166534] hover:bg-[#14532D] active:scale-[0.99] text-white font-bold text-base shadow-md shadow-[#166534]/20 transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-70"
          >
            {isLoading ? (
              <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
            ) : (
              <>
                <span>Create Account</span>
                <CheckCircle2 className="w-4 h-4" />
              </>
            )}
          </button>
        </form>
      </div>

      {/* Footer link */}
      <div className="text-center py-4">
        <p className="text-sm text-[#647067]">
          Already have an account?{' '}
          <button
            id="btn-goto-signin"
            type="button"
            onClick={onNavigateToSignIn}
            className="text-[#166534] font-bold hover:underline transition-all"
          >
            Sign In
          </button>
        </p>
      </div>
    </div>
  );
};
