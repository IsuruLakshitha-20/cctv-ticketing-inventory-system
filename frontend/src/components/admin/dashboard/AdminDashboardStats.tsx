import React from 'react';
import { Ticket, Clock, CheckCircle2, Users, Wrench } from 'lucide-react';
import { StatCard } from '../../common/StatCard';

interface AdminDashboardStatsProps {
  totalTickets: number;
  openTickets: number;
  inProgressTickets: number;
  resolvedTickets: number;
  totalTechs: number;
  availableTechs: number;
}

export const AdminDashboardStats: React.FC<AdminDashboardStatsProps> = ({
  totalTickets,
  openTickets,
  inProgressTickets,
  resolvedTickets,
  totalTechs,
  availableTechs,
}) => {
  return (
    <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3 mb-6">
      <StatCard title="Total Tickets" value={totalTickets} icon={Ticket} iconBgColor="bg-blue-50" iconColor="text-blue-600" />
      <StatCard title="Open Tickets" value={openTickets} change="Action Required" isPositive={false} icon={Clock} iconBgColor="bg-amber-50" iconColor="text-amber-600" />
      <StatCard title="In Progress" value={inProgressTickets} icon={Wrench} iconBgColor="bg-indigo-50" iconColor="text-indigo-600" />
      <StatCard title="Resolved" value={resolvedTickets} icon={CheckCircle2} iconBgColor="bg-emerald-50" iconColor="text-emerald-600" />
      <StatCard title="Technicians" value={totalTechs} icon={Users} iconBgColor="bg-slate-100" iconColor="text-slate-700" />
      <StatCard title="Available Techs" value={availableTechs} change="Ready on Field" icon={Wrench} iconBgColor="bg-teal-50" iconColor="text-teal-600" />
    </div>
  );
};
