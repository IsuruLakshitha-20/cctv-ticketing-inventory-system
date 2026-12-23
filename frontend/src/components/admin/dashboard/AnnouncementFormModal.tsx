import React, { useState } from 'react';
import { toast } from 'sonner';
import type { SystemAnnouncement } from '../../../types/client';
import { PopupModal } from '../../common/PopupModal';

interface AnnouncementFormModalProps {
  isOpen: boolean;
  initial?: SystemAnnouncement | null;
  onClose: () => void;
  onCreate: (ann: Omit<SystemAnnouncement, 'id'>) => void;
  onUpdate: (id: string, patch: Partial<SystemAnnouncement>) => void;
}

const AnnouncementInner: React.FC<Omit<AnnouncementFormModalProps, 'isOpen'>> = ({
  initial, onClose, onCreate, onUpdate,
}) => {
  const [title, setTitle] = useState(initial?.title || '');
  const [content, setContent] = useState(initial?.content || '');
  const [type, setType] = useState<SystemAnnouncement['type']>(initial?.type || 'INFO');
  const [date, setDate] = useState(() => initial?.date || new Date().toISOString().substring(0, 10));

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!title.trim() || !content.trim()) return toast.error('Title and announcement content are required');
    const payload = { title: title.trim(), content: content.trim(), type, date, isActive: initial?.isActive ?? true };
    if (initial) {
      onUpdate(initial.id, payload);
      toast.success('Announcement updated');
    } else {
      onCreate(payload);
      toast.success('Announcement published to portals');
    }
    onClose();
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-3.5 text-xs">
      <input type="text" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Announcement Headline *" required className="w-full px-3 py-2 border border-slate-200 rounded-xl" />
      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        <select value={type} onChange={(e) => setType(e.target.value as SystemAnnouncement['type'])} className="px-3 py-2 border border-slate-200 rounded-xl bg-white">
          <option value="INFO">General Info</option>
          <option value="MAINTENANCE">Maintenance Window</option>
          <option value="ALERT">Urgent Alert</option>
          <option value="PROMO">Update / Promotion</option>
        </select>
        <input type="date" value={date} onChange={(e) => setDate(e.target.value)} className="px-3 py-2 border border-slate-200 rounded-xl" />
      </div>
      <textarea rows={3} value={content} onChange={(e) => setContent(e.target.value)} placeholder="Message details shown on Client portals..." required className="w-full px-3 py-2 border border-slate-200 rounded-xl" />
      <div className="flex justify-end gap-2 pt-2">
        <button type="button" onClick={onClose} className="px-4 py-2 rounded-xl border border-slate-200 font-semibold text-slate-600 hover:bg-slate-50">Cancel</button>
        <button type="submit" className="px-5 py-2 rounded-xl bg-blue-600 text-white font-bold hover:bg-blue-700">{initial ? 'Save Changes' : 'Publish'}</button>
      </div>
    </form>
  );
};

export const AnnouncementFormModal: React.FC<AnnouncementFormModalProps> = (props) => (
  <PopupModal isOpen={props.isOpen} onClose={props.onClose} title={props.initial ? 'Edit Announcement' : 'Publish Announcement'} subtitle="Broadcast updates or maintenance notices across user portals" size="md">
    {props.isOpen && <AnnouncementInner key={props.initial?.id ?? 'new'} {...props} />}
  </PopupModal>
);
