import React, { useState } from 'react';
import { Plus } from 'lucide-react';
import { toast } from 'sonner';
import { useAppDataStore } from '../../store/appDataStore';
import type { ServiceTicket } from '../../types/ticket';
import { PageTitleSection } from '../../components/common/PageTitleSection';
import { ConfirmDeleteModal } from '../../components/common/ConfirmDeleteModal';
import { ViewTicketModal } from '../../components/common/ViewTicketModal';
import { AdminTicketFilterBar } from '../../components/admin/tickets/AdminTicketFilterBar';
import { AdminTicketsTable } from '../../components/admin/tickets/AdminTicketsTable';
import { AssignTechnicianModal } from '../../components/admin/tickets/AssignTechnicianModal';
import { TicketFormModal } from '../../components/admin/tickets/TicketFormModal';

export const AdminTicketsPage: React.FC = () => {
  const { tickets, technicians, clients, addTicket, updateTicket, assignTechnician, deleteTicket } = useAppDataStore();
  const [searchQuery, setSearchQuery] = useState('');
  const [activeStatus, setActiveStatus] = useState('ALL');
  const [assignTarget, setAssignTarget] = useState<ServiceTicket | null>(null);
  const [viewTarget, setViewTarget] = useState<ServiceTicket | null>(null);
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editTarget, setEditTarget] = useState<ServiceTicket | null>(null);
  const [deleteTarget, setDeleteTarget] = useState<ServiceTicket | null>(null);

  const statusOptions = [
    { id: 'ALL', label: 'All Tickets', count: tickets.length },
    { id: 'OPEN', label: 'Open', count: tickets.filter((t) => t.status === 'OPEN').length },
    { id: 'ASSIGNED', label: 'Assigned', count: tickets.filter((t) => t.status === 'ASSIGNED').length },
    { id: 'IN_PROGRESS', label: 'In Progress', count: tickets.filter((t) => t.status === 'IN_PROGRESS').length },
    { id: 'RESOLVED', label: 'Resolved', count: tickets.filter((t) => t.status === 'RESOLVED').length },
  ];

  const filteredTickets = tickets.filter((ticket) => {
    const matchesSearch =
      ticket.ticketNumber.toLowerCase().includes(searchQuery.toLowerCase()) ||
      ticket.clientName.toLowerCase().includes(searchQuery.toLowerCase()) ||
      ticket.subject.toLowerCase().includes(searchQuery.toLowerCase());
    if (!matchesSearch) return false;
    return activeStatus === 'ALL' || ticket.status === activeStatus;
  });

  return (
    <div className="w-full space-y-6">
      <PageTitleSection
        pageTitle="Service Tickets & Technician Dispatch"
        pageSubtitle="Create incidents, edit dispatch priority, assign technicians, and manage lifecycle"
        headerActions={
          <button
            type="button"
            onClick={() => { setEditTarget(null); setIsFormOpen(true); }}
            className="px-4 py-2 rounded-xl bg-blue-600 text-white text-xs font-bold hover:bg-blue-700 flex items-center gap-1.5 shadow-2xs cursor-pointer"
          >
            <Plus className="w-4 h-4" /> <span>Create Ticket</span>
          </button>
        }
      />
      <AdminTicketFilterBar searchQuery={searchQuery} onSearchChange={setSearchQuery} activeStatus={activeStatus} onStatusChange={setActiveStatus} options={statusOptions} />
      <AdminTicketsTable
        tickets={filteredTickets}
        onView={setViewTarget}
        onEdit={(t) => { setEditTarget(t); setIsFormOpen(true); }}
        onDelete={setDeleteTarget}
        onAssignClick={setAssignTarget}
      />
      <TicketFormModal isOpen={isFormOpen} initial={editTarget} clients={clients} onClose={() => { setIsFormOpen(false); setEditTarget(null); }} onCreate={addTicket} onUpdate={updateTicket} />
      <ViewTicketModal ticket={viewTarget} onClose={() => setViewTarget(null)} onEdit={(t) => { setEditTarget(t); setIsFormOpen(true); }} />
      <AssignTechnicianModal ticket={assignTarget} technicians={technicians} onClose={() => setAssignTarget(null)} onAssign={assignTechnician} />
      <ConfirmDeleteModal
        isOpen={Boolean(deleteTarget)}
        onClose={() => setDeleteTarget(null)}
        itemName={deleteTarget ? `${deleteTarget.ticketNumber} (${deleteTarget.subject})` : ''}
        onConfirm={() => { if (deleteTarget) { deleteTicket(deleteTarget.id); toast.success(`Deleted ${deleteTarget.ticketNumber}`); } }}
      />
    </div>
  );
};
