import React from 'react';
import { Phone, UserPlus } from 'lucide-react';
import type { ServiceTicket } from '../../../types/ticket';
import { usePagination } from '../../../hooks/usePagination';
import { StatusBadge } from '../../common/StatusBadge';
import { ActionIconGroup } from '../../common/ActionIconGroup';
import { DataTablePagination } from '../../common/DataTablePagination';

interface AdminTicketsTableProps {
  tickets: ServiceTicket[];
  onView: (ticket: ServiceTicket) => void;
  onEdit: (ticket: ServiceTicket) => void;
  onDelete: (ticket: ServiceTicket) => void;
  onAssignClick: (ticket: ServiceTicket) => void;
}

export const AdminTicketsTable: React.FC<AdminTicketsTableProps> = ({
  tickets, onView, onEdit, onDelete, onAssignClick,
}) => {
  const pg = usePagination(tickets, 8);
  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs overflow-hidden">
      <div className="overflow-x-auto">
        <table className="w-full min-w-[700px] text-left border-collapse">
          <thead>
            <tr className="border-b border-slate-100 bg-slate-50/50 text-[11px] font-bold text-slate-500 uppercase tracking-wider">
              <th className="py-3.5 px-4">Ticket # &amp; Client</th><th className="py-3.5 px-4">Issue &amp; Hardware</th>
              <th className="py-3.5 px-4">Priority</th><th className="py-3.5 px-4">Status</th>
              <th className="py-3.5 px-4">Assigned Tech</th><th className="py-3.5 px-4 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-slate-100 text-xs">
            {pg.pagedItems.length === 0 ? (
              <tr><td colSpan={6} className="py-10 text-center text-slate-400">No tickets match the current filter criteria.</td></tr>
            ) : (
              pg.pagedItems.map((t) => (
                <tr key={t.id} className="hover:bg-slate-50/80 transition-colors">
                  <td className="py-3.5 px-4">
                    <span className="font-mono font-bold text-blue-600 block">{t.ticketNumber}</span>
                    <span className="font-bold text-slate-900 block mt-0.5">{t.clientName}</span>
                    <span className="text-[11px] text-slate-400 flex items-center gap-1 mt-0.5"><Phone className="w-3 h-3" /> {t.clientPhone}</span>
                  </td>
                  <td className="py-3.5 px-4 max-w-xs">
                    <span className="font-semibold text-slate-900 block truncate">{t.subject}</span>
                    <span className="text-[11px] text-slate-400">{t.productName} • {t.serviceType.replace('_', ' ')}</span>
                  </td>
                  <td className="py-3.5 px-4"><StatusBadge status={t.priority} /></td>
                  <td className="py-3.5 px-4"><StatusBadge status={t.status} /></td>
                  <td className="py-3.5 px-4">
                    {t.assignedTechnicianName ? <span className="font-semibold text-slate-800">{t.assignedTechnicianName}</span> : <span className="text-rose-500 font-semibold italic">Unassigned</span>}
                  </td>
                  <td className="py-3.5 px-4 text-right">
                    <ActionIconGroup onView={() => onView(t)} onEdit={() => onEdit(t)} onDelete={() => onDelete(t)}>
                      <button type="button" onClick={() => onAssignClick(t)} title={t.assignedTechnicianName ? 'Reassign Technician' : 'Assign Technician'} className="p-1.5 rounded-lg text-slate-500 hover:text-blue-600 hover:bg-blue-50 transition-colors cursor-pointer">
                        <UserPlus className="w-4 h-4" />
                      </button>
                    </ActionIconGroup>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
      <DataTablePagination currentPage={pg.currentPage} totalPages={pg.totalPages} totalItems={pg.totalItems} pageSize={pg.pageSize} onPageChange={pg.setPage} />
    </div>
  );
};
