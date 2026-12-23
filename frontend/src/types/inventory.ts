/**
 * Inventory and CCTV product models for Lumina.
 */

export type StockStatus = 'IN_STOCK' | 'LOW_STOCK' | 'OUT_OF_STOCK';

export type InventoryCategory =
  | 'IP_CAMERA'
  | 'NVR'
  | 'DVR'
  | 'NETWORKING'
  | 'ACCESSORIES'
  | 'POWER_SUPPLY'
  | 'STORAGE';

export type StockTransactionType =
  | 'STOCK_IN'
  | 'STOCK_OUT'
  | 'ADJUSTMENT'
  | 'RETURN';

export interface InventoryProduct {
  id: string;
  sku: string;
  name: string;
  model: string;
  brand: string;
  category: InventoryCategory;
  description: string;
  currentStock: number;
  thresholdLimit: number;
  unitPrice: number;
  status: StockStatus;
  imageUrl?: string;
  specifications?: Record<string, string>;
  createdAt: string;
  updatedAt: string;
}

export interface StockTransaction {
  id: string;
  productId: string;
  productName: string;
  type: StockTransactionType;
  quantity: number;
  previousStock: number;
  newStock: number;
  referenceNumber: string;
  performedBy: string;
  notes: string;
  createdAt: string;
}
