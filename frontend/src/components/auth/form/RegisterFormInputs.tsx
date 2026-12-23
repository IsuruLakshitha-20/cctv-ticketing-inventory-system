import React from 'react';
import { Lock, Mail, User, UserCheck } from 'lucide-react';

interface RegisterFormInputsProps {
  fullName: string;
  onFullNameChange: (val: string) => void;
  username: string;
  onUsernameChange: (val: string) => void;
  email: string;
  onEmailChange: (val: string) => void;
  password: string;
  onPasswordChange: (val: string) => void;
}

export const RegisterFormInputs: React.FC<RegisterFormInputsProps> = ({
  fullName,
  onFullNameChange,
  username,
  onUsernameChange,
  email,
  onEmailChange,
  password,
  onPasswordChange,
}) => {
  return (
    <div className="space-y-3">
      <div>
        <label className="block text-xs font-semibold text-slate-700 mb-1">Full Name</label>
        <div className="relative flex items-center">
          <UserCheck className="w-4 h-4 text-slate-400 absolute left-3.5 pointer-events-none" />
          <input type="text" placeholder="Your full name" value={fullName} onChange={(e) => onFullNameChange(e.target.value)} className="w-full pl-10 pr-4 py-2 rounded-xl border border-slate-200 text-xs bg-white focus:outline-none focus:border-blue-600" required />
        </div>
      </div>
      <div>
        <label className="block text-xs font-semibold text-slate-700 mb-1">Username</label>
        <div className="relative flex items-center">
          <User className="w-4 h-4 text-slate-400 absolute left-3.5 pointer-events-none" />
          <input type="text" placeholder="Choose a username (min 3 chars)" value={username} onChange={(e) => onUsernameChange(e.target.value)} className="w-full pl-10 pr-4 py-2 rounded-xl border border-slate-200 text-xs bg-white focus:outline-none focus:border-blue-600" required minLength={3} />
        </div>
      </div>
      <div>
        <label className="block text-xs font-semibold text-slate-700 mb-1">Email Address</label>
        <div className="relative flex items-center">
          <Mail className="w-4 h-4 text-slate-400 absolute left-3.5 pointer-events-none" />
          <input type="email" placeholder="name@company.com" value={email} onChange={(e) => onEmailChange(e.target.value)} className="w-full pl-10 pr-4 py-2 rounded-xl border border-slate-200 text-xs bg-white focus:outline-none focus:border-blue-600" required />
        </div>
      </div>
      <div>
        <label className="block text-xs font-semibold text-slate-700 mb-1">Password</label>
        <div className="relative flex items-center">
          <Lock className="w-4 h-4 text-slate-400 absolute left-3.5 pointer-events-none" />
          <input type="password" placeholder="Minimum 6 characters" value={password} onChange={(e) => onPasswordChange(e.target.value)} className="w-full pl-10 pr-4 py-2 rounded-xl border border-slate-200 text-xs bg-white focus:outline-none focus:border-blue-600" required minLength={6} />
        </div>
      </div>
    </div>
  );
};
