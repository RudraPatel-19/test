import React, { useState } from 'react';
import { Eye, EyeOff, ArrowLeft, CheckCircle, AlertCircle, KeyRound, Lock } from 'lucide-react';
import { localAuthService } from './localAuthService';
import { CivicLoopLogo } from '../../components/CivicLoopLogo';

interface ForgotPasswordScreenProps {
  onNavigateToSignIn: () => void;
  onResetSuccess: () => void;
}

export const ForgotPasswordScreen: React.FC<ForgotPasswordScreenProps> = ({
  onNavigateToSignIn,
  onResetSuccess
}) => {
  const [identifier, setIdentifier] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');

  const [showPassword, setShowPassword] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [successMessage, setSuccessMessage] = useState<string | null>(null);
  const [errorMessage, setErrorMessage] = useState<string | null>(null);

  const [identifierError, setIdentifierError] = useState<string | null>(null);
  const [passwordError, setPasswordError] = useState<string | null>(null);
  const [confirmError, setConfirmError] = useState<string | null>(null);

  const validate = () => {
    let isValid = true;
    const cleanId = identifier.trim();

    if (!cleanId) {
      setIdentifierError('Please enter your registered email or mobile number.');
      isValid = false;
    } else {
      setIdentifierError(null);
    }

    if (newPassword.length < 8) {
      setPasswordError('Password must be at least 8 characters.');
      isValid = false;
    } else {
      setPasswordError(null);
    }

    if (newPassword !== confirmPassword) {
      setConfirmError('Passwords do not match.');
      isValid = false;
    } else {
      setConfirmError(null);
    }

    return isValid;
  };

  const handleReset = async (e?: React.FormEvent) => {
    if (e) e.preventDefault();
    setErrorMessage(null);
    setSuccessMessage(null);

    if (!validate() || isLoading) return;

    setIsLoading(true);
    try {
      const result = await localAuthService.resetPassword(identifier, newPassword);
      if (result.success) {
        setSuccessMessage('Password reset successfully! You can now sign in with your new password.');
        setTimeout(() => {
          onResetSuccess();
        }, 1400);
      } else {
        setErrorMessage(result.error || 'Password reset failed.');
      }
    } catch (err) {
      setErrorMessage('An unexpected error occurred during password reset.');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div id="screen-forgot-password" className="min-h-screen bg-[#F7F9F7] flex flex-col justify-between p-6 sm:p-10 font-sans">
      <div className="max-w-md w-full mx-auto my-auto py-6">
        {/* Top Back Nav */}
        <div className="flex items-center justify-between mb-4">
          <button
            id="btn-forgot-back"
            type="button"
            onClick={onNavigateToSignIn}
            className="w-10 h-10 rounded-full bg-white border border-[#E2ECE6] flex items-center justify-center text-[#17211B] hover:bg-slate-50 transition-colors shadow-sm"
          >
            <ArrowLeft className="w-5 h-5" />
          </button>
          <div className="flex items-center gap-1 text-xs font-medium text-[#647067]">
            <KeyRound className="w-4 h-4 text-[#166534]" />
            <span>Local Recovery</span>
          </div>
        </div>

        {/* Heading & Logo */}
        <div className="flex flex-col items-center text-center mb-6">
          <div className="p-2.5 bg-white rounded-2xl shadow-sm border border-[#E2ECE6] mb-3">
            <CivicLoopLogo size={54} variant="emblem" />
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold text-[#17211B] tracking-tight">
            Reset Password
          </h1>
          <p className="text-xs sm:text-sm text-[#647067] mt-1 font-medium max-w-xs mx-auto">
            Verify your registered identifier and set a new password securely on this device.
          </p>
        </div>

        {/* Success Banner */}
        {successMessage && (
          <div className="mb-4 p-3.5 bg-green-50 border border-green-200 rounded-xl flex items-start gap-2.5 text-[#166534] text-sm">
            <CheckCircle className="w-5 h-5 text-[#166534] shrink-0 mt-0.5" />
            <span className="font-medium">{successMessage}</span>
          </div>
        )}

        {/* Error Banner */}
        {errorMessage && (
          <div className="mb-4 p-3.5 bg-red-50 border border-red-200 rounded-xl flex items-start gap-2.5 text-red-700 text-sm">
            <AlertCircle className="w-5 h-5 text-red-600 shrink-0 mt-0.5" />
            <span className="font-medium">{errorMessage}</span>
          </div>
        )}

        {/* Form */}
        <form onSubmit={handleReset} className="space-y-4">
          <div>
            <label className="block text-xs font-semibold text-[#17211B] mb-1">
              Registered email or mobile number
            </label>
            <input
              id="input-forgot-identifier"
              type="text"
              value={identifier}
              onChange={(e) => {
                setIdentifier(e.target.value);
                if (identifierError) setIdentifierError(null);
                if (errorMessage) setErrorMessage(null);
              }}
              placeholder="Enter your registered identifier"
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
              New password (min. 8 characters)
            </label>
            <div className="relative">
              <input
                id="input-forgot-new-password"
                type={showPassword ? 'text' : 'password'}
                value={newPassword}
                onChange={(e) => {
                  setNewPassword(e.target.value);
                  if (passwordError) setPasswordError(null);
                  if (errorMessage) setErrorMessage(null);
                }}
                placeholder="Enter new password"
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
              Confirm new password
            </label>
            <input
              id="input-forgot-confirm-password"
              type={showPassword ? 'text' : 'password'}
              value={confirmPassword}
              onChange={(e) => {
                setConfirmPassword(e.target.value);
                if (confirmError) setConfirmError(null);
                if (errorMessage) setErrorMessage(null);
              }}
              placeholder="Confirm new password"
              className={`w-full px-4 py-3 rounded-xl bg-white border ${
                confirmError ? 'border-red-500' : 'border-[#E2ECE6] focus:border-[#166534]'
              } text-[#17211B] placeholder-[#A3B3A8] text-sm focus:outline-none focus:ring-2 focus:ring-[#166534]/20 transition-all`}
            />
            {confirmError && (
              <p className="text-xs text-red-600 font-medium mt-1 ml-1">{confirmError}</p>
            )}
          </div>

          {/* CTA */}
          <button
            id="btn-forgot-submit"
            type="submit"
            disabled={isLoading}
            className="w-full mt-4 py-3.5 px-6 rounded-2xl bg-[#166534] hover:bg-[#14532D] active:scale-[0.99] text-white font-bold text-base shadow-md shadow-[#166534]/20 transition-all flex items-center justify-center gap-2 cursor-pointer disabled:opacity-70"
          >
            {isLoading ? (
              <div className="w-5 h-5 border-2 border-white border-t-transparent rounded-full animate-spin" />
            ) : (
              <span>Reset & Save Password</span>
            )}
          </button>
        </form>
      </div>

      {/* Back to Sign In Footer */}
      <div className="text-center py-4">
        <button
          id="btn-forgot-return-signin"
          type="button"
          onClick={onNavigateToSignIn}
          className="text-sm text-[#166534] font-bold hover:underline"
        >
          Back to Sign In
        </button>
      </div>
    </div>
  );
};
