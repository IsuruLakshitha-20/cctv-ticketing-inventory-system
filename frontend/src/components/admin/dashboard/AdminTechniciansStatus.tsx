import React from 'react';
import { UserCheck, ArrowRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import type { Technician } from '../../../types/technician';
import { StatusBadge } from '../../common/StatusBadge';
import { useAuthStore } from '../../../store/authStore';

interface AdminTechniciansStatusProps {
  technicians: Technician[];
}

export const AdminTechniciansStatus: React.FC<AdminTechniciansStatusProps> = ({ technicians }) => {
  const role = useAuthStore((s) => s.getPrimaryRole());
  const base = role === 'ROLE_SUPER_ADMIN' ? '/super-admin' : '/admin';

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-teal-50 text-teal-600 flex items-center justify-center">
            <UserCheck className="w-4 h-4" />
          </div>
          <div>
            <h3 className="text-sm font-bold text-slate-800">Field Technicians</h3>
            <p className="text-[11px] text-slate-400">Current assignment and presence</p>
          </div>
        </div>
        <Link to={`${base}/technicians`} className="text-xs font-semibold text-blue-600 flex items-center gap-1">
          <span>All Techs</span>
          <ArrowRight className="w-3.5 h-3.5" />
        </Link>
      </div>

      <div className="space-y-3">
        {technicians.length === 0 ? (
          <p className="text-xs text-slate-400 py-4 text-center">No technicians enrolled yet.</p>
        ) : (
          technicians.map((tech) => (
            <div key={tech.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-between">
              <div>
                <h4 className="text-xs font-bold text-slate-800">{tech.fullName}</h4>
                <p className="text-[11px] text-slate-500">{tech.specialization}</p>
              </div>
              <div className="text-right">
                <StatusBadge status={tech.status} />
                <span className="text-[10px] text-slate-400 block mt-1">{tech.activeJobsCount} active jobs</span>
              </div>
            </div>
          ))
        )}
      </div>
    </div>
  );
};
