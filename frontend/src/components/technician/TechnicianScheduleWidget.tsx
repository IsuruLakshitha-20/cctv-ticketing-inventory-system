import React from 'react';
import { Calendar, Clock, MapPin } from 'lucide-react';
import { useAppDataStore } from '../../store/appDataStore';

export const TechnicianScheduleWidget: React.FC = () => {
  const { tickets } = useAppDataStore();
  const scheduledJobs = tickets.filter((t) => t.status === 'ASSIGNED' || t.status === 'IN_PROGRESS').slice(0, 4);

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5">
      <div className="flex items-center gap-2 mb-4">
        <div className="w-7 h-7 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center">
          <Calendar className="w-4 h-4" />
        </div>
        <div>
          <h3 className="text-sm font-bold text-slate-800">Today&apos;s Schedule</h3>
          <p className="text-[11px] text-slate-400">On-site client service appointments</p>
        </div>
      </div>

      {scheduledJobs.length === 0 ? (
        <p className="text-xs text-slate-400 py-4 text-center">No active appointments scheduled.</p>
      ) : (
        <div className="space-y-3">
          {scheduledJobs.map((job) => (
            <div key={job.id} className="p-3 rounded-xl bg-slate-50/80 border border-slate-100 space-y-1 text-xs">
              <div className="flex items-center justify-between font-bold">
                <span className="text-blue-600 flex items-center gap-1">
                  <Clock className="w-3.5 h-3.5" /> {job.scheduledTime || '09:30 AM'}
                </span>
                <span className="text-slate-400 font-medium flex items-center gap-1 truncate max-w-[130px]">
                  <MapPin className="w-3 h-3 shrink-0" /> {job.clientAddress}
                </span>
              </div>
              <p className="font-bold text-slate-800">{job.clientName}</p>
              <p className="text-slate-500 text-[11px] line-clamp-1">{job.subject}</p>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
