export type ClientType = 'BUSINESS' | 'INDIVIDUAL';

export interface CustomerAsset {
  id: string;
  clientId: string;
  name: string;
  model: string;
  brand: string;
  serialNumber: string;
  category: string;
  installationDate: string;
  warrantyExpiryDate: string;
  isUnderWarranty: boolean;
  location: string;
  status: 'ACTIVE' | 'INACTIVE';
  imageUrl?: string;
}

export interface ClientProfile {
  id: string;
  userId?: string;
  clientCode: string;
  fullName: string;
  companyName?: string;
  clientType: ClientType;
  email: string;
  phone: string;
  address: string;
  status: 'ACTIVE' | 'INACTIVE';
  registeredDate: string;
  registeredAssetsCount: number;
  activeTicketsCount: number;
}

export type Client = ClientProfile;

export interface SystemAnnouncement {
  id: string;
  title: string;
  content: string;
  date: string;
  type: 'MAINTENANCE' | 'PROMO' | 'ALERT' | 'INFO';
  isActive: boolean;
}
