import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { ArrowRight } from 'lucide-react';
import { toast } from 'sonner';
import { useAuthStore } from '../../store/authStore';
import { useAppDataStore } from '../../store/appDataStore';
import { authService } from '../../services/authService';
import type { UserRole } from '../../types/auth';
import { LoginFormInputs } from './form/LoginFormInputs';
import { RegisterFormInputs } from './form/RegisterFormInputs';

export const LoginForm: React.FC = () => {
  const navigate = useNavigate();
  const { setAuth } = useAuthStore();
  const { resetStoreData, syncWithBackend } = useAppDataStore();
  const [mode, setMode] = useState<'LOGIN' | 'REGISTER'>('LOGIN');
  const [fullName, setFullName] = useState('');
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);

  const navigateByRole = (role: UserRole) => {
    const routes: Record<UserRole, string> = {
      ROLE_SUPER_ADMIN: '/super-admin/dashboard',
      ROLE_ADMIN: '/admin/dashboard',
      ROLE_TECHNICIAN: '/technician/dashboard',
      ROLE_CLIENT: '/client/dashboard',
    };
    navigate(routes[role] || '/client/dashboard', { replace: true });
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setIsLoading(true);
    try {
      if (mode === 'REGISTER') {
        await authService.signup({ fullName: fullName.trim(), username: username.trim(), email: email.trim(), password });
        toast.success('Client account created! Please sign in.');
        setMode('LOGIN');
        setPassword('');
      } else {
        const res = await authService.login({ username: username.trim(), password });
        resetStoreData();
        setAuth(res);
        const primaryRole = res.roles[0] || 'ROLE_CLIENT';
        await syncWithBackend(primaryRole);
        toast.success(`Welcome back, ${res.fullName || res.username}!`);
        navigateByRole(primaryRole);
      }
    } catch (err: unknown) {
      const axiosErr = err as { response?: { data?: { message?: string } }; message?: string };
      const msg = axiosErr?.response?.data?.message;
      const fallback = !axiosErr?.response
        ? 'Backend server is not running yet (http://localhost:8080)'
        : mode === 'LOGIN'
          ? 'Invalid username or password'
          : 'Registration failed';
      toast.error(msg || fallback);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="w-full max-w-[420px] bg-white rounded-[28px] p-8 sm:p-10 shadow-sm border border-slate-100 text-left">
      <div className="text-center mb-6">
        <h1 className="text-2xl font-bold text-[#1e293b] tracking-tight">
          {mode === 'LOGIN' ? 'Welcome Back' : 'Client Registration'}
        </h1>
        <p className="text-xs text-[#94a3b8] font-medium mt-1">
          {mode === 'LOGIN' ? 'Sign in with your assigned portal credentials' : 'Register a new customer portal account'}
        </p>
      </div>
      <form onSubmit={handleSubmit} className="space-y-4">
        {mode === 'LOGIN' ? (
          <LoginFormInputs username={username} onUsernameChange={setUsername} password={password} onPasswordChange={setPassword} />
        ) : (
          <RegisterFormInputs fullName={fullName} onFullNameChange={setFullName} username={username} onUsernameChange={setUsername} email={email} onEmailChange={setEmail} password={password} onPasswordChange={setPassword} />
        )}
        <button type="submit" disabled={isLoading} className="w-full py-2.5 px-6 rounded-xl bg-[#0066ff] hover:bg-[#0055d6] text-white font-medium text-xs flex items-center justify-center gap-2 shadow-sm transition-all cursor-pointer disabled:opacity-70">
          <span>{isLoading ? 'Please wait...' : mode === 'LOGIN' ? 'Sign In' : 'Create Client Account'}</span>
          {!isLoading && <ArrowRight className="w-4 h-4" />}
        </button>
      </form>
      <div className="mt-5 text-center text-xs text-slate-500">
        {mode === 'LOGIN' ? (
          <button type="button" onClick={() => setMode('REGISTER')} className="text-blue-600 font-semibold hover:underline">
            New customer? Create a Client account
          </button>
        ) : (
          <button type="button" onClick={() => setMode('LOGIN')} className="text-blue-600 font-semibold hover:underline">
            Already have an account? Sign In
          </button>
        )}
      </div>
    </div>
  );
};
