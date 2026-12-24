import React from 'react';
import { AlertTriangle, Plus } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAppDataStore } from '../../store/appDataStore';

export const TechnicianLowStockWidget: React.FC = () => {
  const navigate = useNavigate();
  const { inventory } = useAppDataStore();
  const lowItems = inventory.filter((p) => p.status === 'LOW_STOCK' || p.status === 'OUT_OF_STOCK').slice(0, 4);

  return (
    <div className="bg-white rounded-2xl border border-slate-100 shadow-2xs p-5">
      <div className="flex items-center justify-between mb-4">
        <div className="flex items-center gap-2">
          <div className="w-7 h-7 rounded-lg bg-amber-50 text-amber-600 flex items-center justify-center">
            <AlertTriangle className="w-4 h-4" />
          </div>
          <div>
            <h3 className="text-sm font-bold text-slate-800">Warehouse Low Stock</h3>
            <p className="text-[11px] text-slate-400">Parts requiring replenishment</p>
          </div>
        </div>
        <button
          type="button"
          onClick={() => navigate('/technician/request-product')}
          className="text-xs font-bold text-blue-600 hover:text-blue-700 flex items-center gap-1"
        >
          <Plus className="w-3.5 h-3.5" />
          <span>Request Parts</span>
        </button>
      </div>

      {lowItems.length === 0 ? (
        <p className="text-xs text-emerald-600 font-medium py-3 text-center">All critical warehouse parts in stock.</p>
      ) : (
        <div className="space-y-2.5">
          {lowItems.map((item) => (
            <div key={item.id} className="p-3 rounded-xl bg-slate-50 border border-slate-100 flex items-center justify-between text-xs">
              <div className="min-w-0 pr-2">
                <p className="font-bold text-slate-800 truncate">{item.name}</p>
                <p className="text-[11px] text-amber-600 font-semibold">{item.currentStock} units remaining</p>
              </div>
              <span className={`px-2 py-0.5 rounded-full text-[10px] font-bold shrink-0 ${
                item.status === 'OUT_OF_STOCK' ? 'bg-rose-100 text-rose-700' : 'bg-amber-100 text-amber-700'
              }`}>
                {item.status === 'OUT_OF_STOCK' ? 'Out' : 'Low'}
              </span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
