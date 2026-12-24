import React, { useState } from 'react';
import { useAppDataStore } from '../../store/appDataStore';
import { useAuthStore } from '../../store/authStore';
import type { ServiceTicket } from '../../types/ticket';
import { ViewTicketModal } from '../../components/common/ViewTicketModal';
import { TechnicianWelcomeBanner } from '../../components/technician/TechnicianWelcomeBanner';
import { TechnicianMetricsGrid } from '../../components/technician/TechnicianMetricsGrid';
import { TechnicianOngoingJobsTable } from '../../components/technician/TechnicianOngoingJobsTable';
import { TechnicianScheduleWidget } from '../../components/technician/TechnicianScheduleWidget';
import { TechnicianLowStockWidget } from '../../components/technician/TechnicianLowStockWidget';
import { OngoingJobModal } from '../../components/technician/OngoingJobModal';

export const TechnicianDashboardPage: React.FC = () => {
  const { user } = useAuthStore();
  const { tickets, updateTicketStatus, addTechnicianReport } = useAppDataStore();
  const [viewJob, setViewJob] = useState<ServiceTicket | null>(null);
  const [manageJob, setManageJob] = useState<ServiceTicket | null>(null);

  const assignedTickets = tickets.filter((t) => t.status === 'ASSIGNED' || t.status === 'IN_PROGRESS');
  const ongoing = tickets.filter((t) => t.status === 'IN_PROGRESS').length;
  const pending = tickets.filter((t) => t.status === 'ASSIGNED').length;
  const completed = tickets.filter((t) => t.status === 'RESOLVED' || t.status === 'CLOSED').length;

  return (
    <div className="w-full space-y-6">
      <TechnicianWelcomeBanner techName={user?.fullName || 'Field Technician'} />
      <TechnicianMetricsGrid assignedCount={assignedTickets.length} ongoingCount={ongoing} pendingCount={pending} completedMonthCount={completed} />
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <TechnicianOngoingJobsTable tickets={assignedTickets} onViewJob={setViewJob} onManageJob={setManageJob} />
        </div>
        <div className="lg:col-span-1 space-y-6">
          <TechnicianScheduleWidget />
          <TechnicianLowStockWidget />
        </div>
      </div>
      <ViewTicketModal ticket={viewJob} onClose={() => setViewJob(null)} onEdit={setManageJob} />
      <OngoingJobModal ticket={manageJob} onClose={() => setManageJob(null)} onUpdateStatus={updateTicketStatus} onSubmitReport={addTechnicianReport} />
    </div>
  );
};
