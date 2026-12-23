/**
 * Product and replacement request models for Lumina.
 */

export type ProductRequestStatus =
  | 'PENDING'
  | 'APPROVED'
  | 'REJECTED'
  | 'FULFILLED';

export type ProductRequestPurpose =
  | 'NEW_INSTALLATION'
  | 'REPLACEMENT'
  | 'UPGRADE'
  | 'EXPANSION'
  | 'OTHER';

export interface ProductRequestItem {
  productId: string;
  productName: string;
  productModel: string;
  category: string;
  quantity: number;
  purpose: ProductRequestPurpose;
  specificRequirements?: string;
}

export interface ProductRequest {
  id: string;
  requestNumber: string;
  requesterType: 'CLIENT' | 'TECHNICIAN';
  requesterId: string;
  requesterName: string;
  requesterPhone: string;
  relatedTicketNumber?: string;
  items: ProductRequestItem[];
  status: ProductRequestStatus;
  adminNotes?: string;
  reviewedBy?: string;
  reviewedAt?: string;
  createdAt: string;
}
