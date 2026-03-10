import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../../shared/services/order.service';
import { Order, OrderStatus } from '../../../shared/models/order.model';

@Component({
  selector: 'app-list-orders',
  templateUrl: './list-orders.component.html',
  styleUrls: ['./list-orders.component.scss']
})
export class ListOrdersComponent implements OnInit {
  orders: Order[] = [];
  loading = false;
  selectedStatus: OrderStatus | null = null;
  statuses = Object.values(OrderStatus);

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(status?: OrderStatus): void {
    this.loading = true;
    this.selectedStatus = status || null;

    if (status) {
      this.orderService.getOrdersByStatus(status).subscribe({
        next: (response) => {
          this.orders = response.data || [];
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
    }
  }

  getStatusBadgeClass(status: OrderStatus): string {
    const statusClasses: { [key in OrderStatus]: string } = {
      [OrderStatus.PENDING]: 'badge-warning',
      [OrderStatus.IN_QUEUE]: 'badge-info',
      [OrderStatus.APPROVED]: 'badge-success',
      [OrderStatus.REJECTED]: 'badge-danger',
      [OrderStatus.PROCESSING]: 'badge-primary',
      [OrderStatus.READY_TO_DELIVER]: 'badge-info',
      [OrderStatus.DELIVERED]: 'badge-success',
      [OrderStatus.CANCELLED]: 'badge-secondary'
    };
    return statusClasses[status];
  }
}