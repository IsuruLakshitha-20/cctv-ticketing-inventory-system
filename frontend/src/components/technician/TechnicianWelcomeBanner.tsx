import React from 'react';
import { Calendar } from 'lucide-react';
import { BackNavButton } from '../common/BackNavButton';

interface TechWelcomeBannerProps {
  techName: string;
}

const TODAY_TEXT = new Intl.DateTimeFormat('en-US', {
  weekday: 'long',
  month: 'short',
  day: 'numeric',
  year: 'numeric',
}).format(new Date());

export const TechnicianWelcomeBanner: React.FC<TechWelcomeBannerProps> = ({ techName }) => {
  return (
    <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-6">
      <div className="flex items-start sm:items-center gap-3">
        <BackNavButton />
        <div>
          <h1 className="text-xl sm:text-2xl font-bold text-slate-800 tracking-tight">
            Welcome Back, {techName}!
          </h1>
          <p className="text-xs sm:text-sm text-slate-500 font-medium mt-1">
            Here is your work overview for today. Stay on track and keep things running smoothly.
          </p>
        </div>
      </div>
      <div className="inline-flex items-center gap-2 px-3.5 py-1.5 bg-white border border-slate-200/80 rounded-xl text-xs font-semibold text-slate-600 shadow-2xs self-start sm:self-auto">
        <Calendar className="w-3.5 h-3.5 text-blue-600" />
        <span>{TODAY_TEXT}</span>
      </div>
    </div>
  );
};
