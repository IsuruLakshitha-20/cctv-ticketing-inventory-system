export type TechnicianStatus = 'AVAILABLE' | 'ON_ASSIGNMENT' | 'OFFLINE';

export interface Technician {
  id: string;
  userId?: string;
  employeeId: string;
  fullName: string;
  email: string;
  phone: string;
  specialization: string;
  nicNumber: string;
  status: TechnicianStatus;
  activeJobsCount: number;
  completedJobsCount: number;
  averageRating: number;
  avatarUrl?: string;
}

export interface TechnicianReport {
  id: string;
  reportNumber: string;
  ticketId: string;
  ticketNumber: string;
  technicianId: string;
  technicianName: string;
  clientName: string;
  serviceDate: string;
  workDone: string;
  findings: string;
  partsUsed: Array<{
    productId: string;
    productName: string;
    quantity: number;
  }>;
  status: 'PENDING_REVIEW' | 'APPROVED' | 'REJECTED';
  images?: string[];
  createdAt: string;
}
