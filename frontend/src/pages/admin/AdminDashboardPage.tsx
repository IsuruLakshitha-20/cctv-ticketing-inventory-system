import React, { useState } from 'react';
import { useAppDataStore } from '../../store/appDataStore';
import type { ServiceTicket } from '../../types/ticket';
import { PageTitleSection } from '../../components/common/PageTitleSection';
import { ViewTicketModal } from '../../components/common/ViewTicketModal';
import { AdminDashboardStats } from '../../components/admin/dashboard/AdminDashboardStats';
import { AdminQuickActionsBar } from '../../components/admin/dashboard/AdminQuickActionsBar';
import { AdminLowStockAlerts } from '../../components/admin/dashboard/AdminLowStockAlerts';
import { AdminTechniciansStatus } from '../../components/admin/dashboard/AdminTechniciansStatus';
import { AdminAnnouncementsPanel } from '../../components/admin/dashboard/AdminAnnouncementsPanel';
import { ClientTicketsTable } from '../../components/client/dashboard/ClientTicketsTable';

export const AdminDashboardPage: React.FC = () => {
  const { tickets, inventory, technicians, announcements, addAnnouncement, updateAnnouncement, deleteAnnouncement } = useAppDataStore();
  const [selectedTicket, setSelectedTicket] = useState<ServiceTicket | null>(null);

  const openTickets = tickets.filter((t) => t.status === 'OPEN').length;
  const inProgress = tickets.filter((t) => t.status === 'IN_PROGRESS' || t.status === 'ASSIGNED').length;
  const resolved = tickets.filter((t) => t.status === 'RESOLVED' || t.status === 'CLOSED').length;
  const availableTechs = technicians.filter((t) => t.status === 'AVAILABLE').length;

  return (
    <div className="w-full space-y-6">
      <PageTitleSection
        pageTitle="Operational Command Dashboard"
        pageSubtitle="Real-time oversight of service tickets, inventory thresholds, and field technicians"
      />
      <AdminDashboardStats
        totalTickets={tickets.length}
        openTickets={openTickets}
        inProgressTickets={inProgress}
        resolvedTickets={resolved}
        totalTechs={technicians.length}
        availableTechs={availableTechs}
      />
      <AdminQuickActionsBar />
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2 space-y-6">
          <ClientTicketsTable tickets={tickets} onViewTicket={setSelectedTicket} />
          <AdminAnnouncementsPanel announcements={announcements} onCreate={addAnnouncement} onUpdate={updateAnnouncement} onDelete={deleteAnnouncement} />
        </div>
        <div className="lg:col-span-1 space-y-6">
          <AdminLowStockAlerts inventory={inventory} />
          <AdminTechniciansStatus technicians={technicians} />
        </div>
      </div>
      <ViewTicketModal ticket={selectedTicket} onClose={() => setSelectedTicket(null)} />
    </div>
  );
};
