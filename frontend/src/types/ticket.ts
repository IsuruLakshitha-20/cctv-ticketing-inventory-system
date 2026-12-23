/**
 * Service ticket types and lifecycle definitions for Lumina.
 */

export type TicketPriority = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';

export type TicketStatus =
  | 'OPEN'
  | 'ASSIGNED'
  | 'IN_PROGRESS'
  | 'WAITING'
  | 'RESOLVED'
  | 'CLOSED';

export type ServiceType =
  | 'REPAIR_FIX'
  | 'MAINTENANCE'
  | 'INSTALLATION'
  | 'INSPECTION'
  | 'OTHER';

export interface TicketAttachment {
  id: string;
  name: string;
  url: string;
  size: string;
  uploadedAt: string;
}

export interface TicketComment {
  id: string;
  authorName: string;
  authorRole: string;
  message: string;
  createdAt: string;
}

export interface ServiceTicket {
  id: string;
  ticketNumber: string;
  subject: string;
  description: string;
  serviceType: ServiceType;
  priority: TicketPriority;
  status: TicketStatus;
  clientId: string;
  clientName: string;
  clientCompany?: string;
  clientPhone: string;
  clientAddress: string;
  productId: string;
  productName: string;
  productModel: string;
  assignedTechnicianId?: string;
  assignedTechnicianName?: string;
  assignedTechnicianPhone?: string;
  scheduledDate?: string;
  scheduledTime?: string;
  resolutionNotes?: string;
  createdAt: string;
  updatedAt: string;
  attachments?: TicketAttachment[];
  comments?: TicketComment[];
  rating?: number;
  feedback?: string;
}
