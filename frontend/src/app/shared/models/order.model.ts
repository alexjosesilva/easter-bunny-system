export enum OrderStatus {
  PENDING = 'PENDING',
  IN_QUEUE = 'IN_QUEUE',
  APPROVED = 'APPROVED',
  REJECTED = 'REJECTED',
  PROCESSING = 'PROCESSING',
  READY_TO_DELIVER = 'READY_TO_DELIVER',
  DELIVERED = 'DELIVERED',
  CANCELLED = 'CANCELLED'
}

export enum BehaviorLevel {
  EXCELLENT = 'EXCELLENT',
  GOOD = 'GOOD',
  AVERAGE = 'AVERAGE',
  POOR = 'POOR'
}

export enum DeliveryPreference {
  BASKET = 'BASKET',
  CHOCOLATE = 'CHOCOLATE',
  TOY = 'TOY',
  MIXED = 'MIXED'
}

export interface Order {
  id?: string;
  childName: string;
  childAge: number;
  city: string;
  state: string;
  wishList: string[];
  behaviorLevel: BehaviorLevel;
  additionalNotes?: string;
  deliveryPreference: DeliveryPreference;
  status?: OrderStatus;
  createdAt?: Date;
  updatedAt?: Date;
  approvedBy?: string;
  rejectionReason?: string;
  priority?: number;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data?: T;
  errors?: string[];
  timestamp?: Date;
}