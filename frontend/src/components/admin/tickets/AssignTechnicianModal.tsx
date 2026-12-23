import React, { useState } from 'react';
import { toast } from 'sonner';
import { Phone, MapPin, Sparkles } from 'lucide-react';
import type { ServiceTicket, TicketPriority } from '../../../types/ticket';
import type { Technician } from '../../../types/technician';
import { PopupModal } from '../../common/PopupModal';
import { StatusBadge } from '../../common/StatusBadge';

interface AssignTechnicianModalProps {
  ticket: ServiceTicket | null;
  technicians: Technician[];
  onClose: () => void;
  onAssign: (ticketId: string, techId: string, techName: string, techPhone: string, priority: TicketPriority) => void;
}

const AssignInner: React.FC<{ ticket: ServiceTicket; technicians: Technician[]; onClose: () => void; onAssign: AssignTechnicianModalProps['onAssign'] }> = ({
  ticket, technicians, onClose, onAssign,
}) => {
  const [selectedTechId, setSelectedTechId] = useState(ticket.assignedTechnicianId || '');

  const handleAutoAssign = () => {
    const available = technicians.find((t) => t.status === 'AVAILABLE') || technicians[0];
    if (!available) return toast.error('No technicians registered yet.');
    setSelectedTechId(available.userId || available.id);
    toast.success(`Suggested: ${available.fullName}`);
  };

  const handleSave = () => {
    const tech = technicians.find((t) => (t.userId || t.id) === selectedTechId || t.id === selectedTechId);
    if (!tech) return toast.error('Please select a technician to assign');
    onAssign(ticket.id, tech.userId || tech.id, tech.fullName, tech.phone, ticket.priority);
    toast.success(`Assigned ${ticket.ticketNumber} to ${tech.fullName}`);
    onClose();
  };

  return (
    <div className="space-y-4 text-xs">
      <div className="p-3 bg-slate-50 rounded-xl border border-slate-100 space-y-1">
        <h4 className="font-bold text-slate-800">{ticket.clientName} • {ticket.subject}</h4>
        <p className="text-slate-600 flex items-center gap-1.5"><Phone className="w-3.5 h-3.5 text-slate-400" /> {ticket.clientPhone}</p>
        <p className="text-slate-600 flex items-center gap-1.5"><MapPin className="w-3.5 h-3.5 text-slate-400" /> {ticket.clientAddress}</p>
      </div>
      <div>
        <div className="flex items-center justify-between mb-2">
          <h4 className="font-bold text-slate-600 uppercase text-[11px]">Select Field Technician</h4>
          <button type="button" onClick={handleAutoAssign} className="inline-flex items-center gap-1 text-[11px] font-bold text-blue-600 bg-blue-50 px-2.5 py-1 rounded-lg cursor-pointer">
            <Sparkles className="w-3 h-3" /> Suggest Available
          </button>
        </div>
        {technicians.length === 0 ? (
          <p className="p-4 text-center bg-slate-50 rounded-xl text-slate-400">No technicians enrolled yet.</p>
        ) : (
          <div className="space-y-2 max-h-56 overflow-y-auto">
            {technicians.map((t) => {
              const key = t.userId || t.id;
              return (
                <div key={t.id} onClick={() => setSelectedTechId(key)} className={`p-2.5 rounded-xl border cursor-pointer flex items-center justify-between ${key === selectedTechId ? 'border-blue-600 bg-blue-50/50' : 'border-slate-200 bg-white hover:bg-slate-50'}`}>
                  <div><h5 className="font-bold text-slate-800">{t.fullName}</h5><p className="text-[11px] text-slate-400">{t.specialization}</p></div>
                  <StatusBadge status={t.status} />
                </div>
              );
            })}
          </div>
        )}
      </div>
      <div className="flex justify-end gap-2 pt-2">
        <button type="button" onClick={onClose} className="px-4 py-2 rounded-xl border border-slate-200 font-bold text-slate-600">Cancel</button>
        <button type="button" onClick={handleSave} className="px-5 py-2 rounded-xl bg-blue-600 text-white font-bold hover:bg-blue-700">Confirm Assignment</button>
      </div>
    </div>
  );
};

export const AssignTechnicianModal: React.FC<AssignTechnicianModalProps> = ({ ticket, technicians, onClose, onAssign }) => (
  <PopupModal isOpen={Boolean(ticket)} onClose={onClose} title={ticket ? `Dispatch ${ticket.ticketNumber}` : ''} subtitle="Assign qualified field technician" size="md">
    {ticket && <AssignInner key={ticket.id} ticket={ticket} technicians={technicians} onClose={onClose} onAssign={onAssign} />}
  </PopupModal>
);
