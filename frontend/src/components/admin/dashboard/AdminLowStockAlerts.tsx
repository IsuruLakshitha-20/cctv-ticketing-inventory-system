import React from 'react';
import { AlertCircle, ArrowUpRight } from 'lucide-react';
import { Link } from 'react-router-dom';
import type { InventoryProduct } from '../../../types/inventory';
import { useAuthStore } from '../../../store/authStore';

interface AdminLowStockAlertsProps {
  inventory: InventoryProduct[];
}

export const AdminLowStockAlerts: React.FC<AdminLowStockAlertsProps> = ({ inventory }) => {
  const role = useAuthStore((s) => s.getPrimaryRole());
  const base = role === 'ROLE_SUPER_ADMIN' ? '/super-admin' : '/admin';
  const lowStockItems = inventory.filter((i) => i.currentStock <= i.thresholdLimit);

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-rose-50 text-rose-600 flex items-center justify-center">
            <AlertCircle className="w-4 h-4" />
          </div>
          <div>
            <h3 className="text-sm font-bold text-slate-800">Low Stock Alerts</h3>
            <p className="text-[11px] text-slate-400">Inventory items near depletion</p>
          </div>
        </div>
        <Link to={`${base}/products`} className="text-xs font-semibold text-blue-600 hover:text-blue-700 flex items-center gap-1">
          <span>Manage</span>
          <ArrowUpRight className="w-3.5 h-3.5" />
        </Link>
      </div>

      <div className="space-y-2.5">
        {lowStockItems.length === 0 ? (
          <p className="text-xs text-slate-400 py-4 text-center">All inventory items are sufficiently stocked.</p>
        ) : (
          lowStockItems.map((item) => (
            <div key={item.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-between">
              <div>
                <h4 className="text-xs font-bold text-slate-800 line-clamp-1">{item.name}</h4>
                <p className="text-[11px] font-mono text-slate-400">{item.model} • Min: {item.thresholdLimit}</p>
              </div>
              <span className={`px-2.5 py-1 rounded-full text-xs font-bold ${item.currentStock === 0 ? 'bg-rose-50 text-rose-600 border border-rose-200' : 'bg-amber-50 text-amber-600 border border-amber-200'}`}>
                {item.currentStock} Units Left
              </span>
            </div>
          ))
        )}
      </div>
    </div>
  );
};
