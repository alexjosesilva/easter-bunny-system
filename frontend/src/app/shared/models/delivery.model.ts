export enum DeliveryStatus {
  PENDING = 'PENDING',
  ASSIGNED = 'ASSIGNED',
  IN_TRANSIT = 'IN_TRANSIT',
  DELIVERED = 'DELIVERED',
  FAILED = 'FAILED'
}

export interface Delivery {
  id?: string;
  orderId: string;
  childName: string;
  address: string;
  city: string;
  state: string;
  status?: DeliveryStatus;
  assignedOperator?: string;
  estimatedDeliveryDate?: Date;
  actualDeliveryDate?: Date;
  deliveryNotes?: string;
  createdAt?: Date;
  updatedAt?: Date;
}