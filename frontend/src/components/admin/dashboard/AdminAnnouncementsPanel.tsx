import React, { useState } from 'react';
import { Megaphone, Plus } from 'lucide-react';
import { toast } from 'sonner';
import type { SystemAnnouncement } from '../../../types/client';
import { ActionIconGroup } from '../../common/ActionIconGroup';
import { ConfirmDeleteModal } from '../../common/ConfirmDeleteModal';
import { AnnouncementFormModal } from './AnnouncementFormModal';

interface AdminAnnouncementsPanelProps {
  announcements: SystemAnnouncement[];
  onCreate: (ann: Omit<SystemAnnouncement, 'id'>) => void;
  onUpdate: (id: string, patch: Partial<SystemAnnouncement>) => void;
  onDelete: (id: string) => void;
}

export const AdminAnnouncementsPanel: React.FC<AdminAnnouncementsPanelProps> = ({
  announcements, onCreate, onUpdate, onDelete,
}) => {
  const [isFormOpen, setIsFormOpen] = useState(false);
  const [editItem, setEditItem] = useState<SystemAnnouncement | null>(null);
  const [deleteItem, setDeleteItem] = useState<SystemAnnouncement | null>(null);

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5">
      <div className="flex items-center justify-between gap-2 mb-4">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-blue-50 text-blue-600 flex items-center justify-center"><Megaphone className="w-4 h-4" /></div>
          <div>
            <h3 className="text-sm font-bold text-slate-800">Portal Announcements</h3>
            <p className="text-[11px] text-slate-400">Broadcast notices visible to clients</p>
          </div>
        </div>
        <button type="button" onClick={() => { setEditItem(null); setIsFormOpen(true); }} className="inline-flex items-center gap-1 px-3 py-1.5 rounded-xl bg-blue-600 text-white text-xs font-bold hover:bg-blue-700 cursor-pointer">
          <Plus className="w-3.5 h-3.5" /> <span>Publish</span>
        </button>
      </div>
      {announcements.length === 0 ? (
        <p className="text-xs text-slate-400 py-6 text-center bg-slate-50/70 rounded-xl border border-slate-100">
          No announcements published yet. Click &quot;Publish&quot; to broadcast an update.
        </p>
      ) : (
        <div className="space-y-2.5">
          {announcements.map((a) => (
            <div key={a.id} className="p-3 rounded-xl bg-slate-50/80 border border-slate-100 flex items-start justify-between gap-3 text-xs">
              <div className="min-w-0">
                <div className="flex items-center gap-2 flex-wrap">
                  <span className="font-bold text-slate-800">{a.title}</span>
                  <span className="px-2 py-0.5 rounded-full text-[10px] font-bold bg-blue-50 text-blue-600">{a.type}</span>
                </div>
                <p className="text-slate-500 mt-1 line-clamp-2">{a.content}</p>
              </div>
              <ActionIconGroup onEdit={() => { setEditItem(a); setIsFormOpen(true); }} onDelete={() => setDeleteItem(a)} />
            </div>
          ))}
        </div>
      )}
      <AnnouncementFormModal isOpen={isFormOpen} initial={editItem} onClose={() => { setIsFormOpen(false); setEditItem(null); }} onCreate={onCreate} onUpdate={onUpdate} />
      <ConfirmDeleteModal
        isOpen={Boolean(deleteItem)}
        onClose={() => setDeleteItem(null)}
        itemName={deleteItem ? deleteItem.title : ''}
        onConfirm={() => { if (deleteItem) { onDelete(deleteItem.id); toast.success('Announcement deleted'); } }}
      />
    </div>
  );
};
