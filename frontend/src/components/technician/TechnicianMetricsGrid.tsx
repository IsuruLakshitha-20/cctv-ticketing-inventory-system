import React from 'react';
import { Ticket, CheckCircle2, Clock, AlertTriangle } from 'lucide-react';
import { StatCard } from '../common/StatCard';

interface TechnicianMetricsGridProps {
  assignedCount: number;
  ongoingCount: number;
  pendingCount: number;
  completedMonthCount: number;
}

export const TechnicianMetricsGrid: React.FC<TechnicianMetricsGridProps> = ({
  assignedCount,
  ongoingCount,
  pendingCount,
  completedMonthCount,
}) => {
  return (
    <div className="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
      <StatCard title="Assigned Tickets" value={assignedCount} icon={Ticket} iconBgColor="bg-blue-50" iconColor="text-blue-600" />
      <StatCard title="Completed This Month" value={completedMonthCount} change="+20% vs last month" icon={CheckCircle2} iconBgColor="bg-emerald-50" iconColor="text-emerald-600" />
      <StatCard title="In Progress" value={ongoingCount} icon={Clock} iconBgColor="bg-amber-50" iconColor="text-amber-600" />
      <StatCard title="Pending Start" value={pendingCount} isPositive={false} icon={AlertTriangle} iconBgColor="bg-rose-50" iconColor="text-rose-600" />
    </div>
  );
};
