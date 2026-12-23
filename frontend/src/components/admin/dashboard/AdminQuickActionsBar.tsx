import React from 'react';
import { useNavigate } from 'react-router-dom';
import { Ticket, Box, Users, Wrench } from 'lucide-react';
import { useAuthStore } from '../../../store/authStore';

export const AdminQuickActionsBar: React.FC = () => {
  const navigate = useNavigate();
  const role = useAuthStore((s) => s.getPrimaryRole());
  const base = role === 'ROLE_SUPER_ADMIN' ? '/super-admin' : '/admin';

  const actions = [
    { label: 'Dispatch Ticket', icon: Ticket, onClick: () => navigate(`${base}/tickets`), color: 'bg-blue-600 text-white' },
    { label: 'New Inventory Item', icon: Box, onClick: () => navigate(`${base}/products`), color: 'bg-indigo-600 text-white' },
    { label: 'Add Technician', icon: Wrench, onClick: () => navigate(`${base}/technicians`), color: 'bg-teal-600 text-white' },
    { label: 'Register Client', icon: Users, onClick: () => navigate(`${base}/clients`), color: 'bg-slate-800 text-white' },
  ];

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5 mb-6">
      <h3 className="text-xs font-bold text-slate-600 uppercase tracking-wider mb-3">Quick Operational Actions</h3>
      <div className="grid grid-cols-2 sm:grid-cols-4 gap-3">
        {actions.map((act) => {
          const Icon = act.icon;
          return (
            <button
              key={act.label}
              type="button"
              onClick={act.onClick}
              className={`p-3 rounded-xl flex items-center justify-center gap-2 text-xs font-bold shadow-2xs hover:opacity-90 transition-all ${act.color}`}
            >
              <Icon className="w-4 h-4" />
              <span>{act.label}</span>
            </button>
          );
        })}
      </div>
    </div>
  );
};
