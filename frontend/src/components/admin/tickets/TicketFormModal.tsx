import React, { useState } from 'react';
import { toast } from 'sonner';
import type { ClientProfile } from '../../../types/client';
import type { ServiceTicket, ServiceType, TicketPriority, TicketStatus } from '../../../types/ticket';
import { PopupModal } from '../../common/PopupModal';

interface TicketFormModalProps {
  isOpen: boolean;
  initial?: ServiceTicket | null;
  clients: ClientProfile[];
  onClose: () => void;
  onCreate: (data: Omit<ServiceTicket, 'id' | 'ticketNumber' | 'createdAt' | 'updatedAt'>) => void;
  onUpdate: (id: string, patch: Partial<ServiceTicket>) => void;
}

const TicketFormInner: React.FC<Omit<TicketFormModalProps, 'isOpen'>> = ({ initial, clients, onClose, onCreate, onUpdate }) => {
  const [form, setForm] = useState({
    clientId: initial?.clientId || clients[0]?.userId || clients[0]?.id || '',
    subject: initial?.subject || '', description: initial?.description || '',
    serviceType: (initial?.serviceType || 'REPAIR_FIX') as ServiceType,
    priority: (initial?.priority || 'MEDIUM') as TicketPriority,
    status: (initial?.status || 'OPEN') as TicketStatus,
    scheduledDate: initial?.scheduledDate || '', resolutionNotes: initial?.resolutionNotes || '',
  });
  const set = <K extends keyof typeof form>(k: K, v: (typeof form)[K]) => setForm((p) => ({ ...p, [k]: v }));

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.subject.trim() || !form.description.trim()) return toast.error('Subject and description are required');
    if (initial) {
      onUpdate(initial.id, {
        subject: form.subject.trim(), description: form.description.trim(),
        serviceType: form.serviceType, priority: form.priority, status: form.status,
        scheduledDate: form.scheduledDate, resolutionNotes: form.resolutionNotes,
      });
      toast.success(`Updated ticket ${initial.ticketNumber}`);
    } else {
      const cli = clients.find((c) => (c.userId || c.id) === form.clientId || c.id === form.clientId);
      onCreate({
        subject: form.subject.trim(), description: form.description.trim(),
        serviceType: form.serviceType, priority: form.priority, status: form.status,
        clientId: cli ? (cli.userId || cli.id) : form.clientId, clientName: cli?.fullName || 'Walk-in Client',
        clientCompany: cli?.companyName, clientPhone: cli?.phone || '', clientAddress: cli?.address || '',
        productId: 'srv-0', productName: 'CCTV System', productModel: 'Standard', scheduledDate: form.scheduledDate,
      });
      toast.success('Created new service ticket');
    }
    onClose();
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-3 text-xs">
      {!initial && (
        <select value={form.clientId} onChange={(e) => set('clientId', e.target.value)} className="w-full px-3 py-2 border border-slate-200 rounded-xl bg-white" required>
          <option value="">Select Client *</option>
          {clients.map((c) => <option key={c.id} value={c.userId || c.id}>{c.fullName} ({c.clientCode})</option>)}
        </select>
      )}
      <input type="text" value={form.subject} onChange={(e) => set('subject', e.target.value)} placeholder="Subject / Issue Title *" required className="w-full px-3 py-2 border border-slate-200 rounded-xl" />
      <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
        <select value={form.serviceType} onChange={(e) => set('serviceType', e.target.value as ServiceType)} className="px-2.5 py-2 border border-slate-200 rounded-xl bg-white">
          <option value="REPAIR_FIX">Repair / Fix</option><option value="INSTALLATION">Installation</option>
          <option value="MAINTENANCE">Maintenance</option><option value="INSPECTION">Inspection</option>
        </select>
        <select value={form.priority} onChange={(e) => set('priority', e.target.value as TicketPriority)} className="px-2.5 py-2 border border-slate-200 rounded-xl bg-white">
          <option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option><option value="CRITICAL">Critical</option>
        </select>
        <select value={form.status} onChange={(e) => set('status', e.target.value as TicketStatus)} className="px-2.5 py-2 border border-slate-200 rounded-xl bg-white">
          <option value="OPEN">Open</option><option value="ASSIGNED">Assigned</option><option value="IN_PROGRESS">In Progress</option>
          <option value="WAITING">Waiting</option><option value="RESOLVED">Resolved</option><option value="CLOSED">Closed</option>
        </select>
      </div>
      <textarea rows={3} value={form.description} onChange={(e) => set('description', e.target.value)} placeholder="Issue description *" required className="w-full px-3 py-2 border border-slate-200 rounded-xl" />
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <input type="date" value={form.scheduledDate} onChange={(e) => set('scheduledDate', e.target.value)} className="px-3 py-2 border border-slate-200 rounded-xl" />
        <input type="text" value={form.resolutionNotes} onChange={(e) => set('resolutionNotes', e.target.value)} placeholder="Resolution / dispatch notes" className="px-3 py-2 border border-slate-200 rounded-xl" />
      </div>
      <div className="flex justify-end gap-2 pt-2">
        <button type="button" onClick={onClose} className="px-4 py-2 rounded-xl border border-slate-200 font-semibold text-slate-600 hover:bg-slate-50">Cancel</button>
        <button type="submit" className="px-5 py-2 rounded-xl bg-blue-600 text-white font-bold hover:bg-blue-700">{initial ? 'Save Changes' : 'Create Ticket'}</button>
      </div>
    </form>
  );
};

export const TicketFormModal: React.FC<TicketFormModalProps> = (props) => (
  <PopupModal isOpen={props.isOpen} onClose={props.onClose} title={props.initial ? `Edit Ticket • ${props.initial.ticketNumber}` : 'Create Service Ticket'} subtitle="Manage service request details & lifecycle" size="md">
    {props.isOpen && <TicketFormInner key={props.initial?.id ?? 'new'} {...props} />}
  </PopupModal>
);
