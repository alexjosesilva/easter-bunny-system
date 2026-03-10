import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { OrderService } from '../../../shared/services/order.service';
import { BehaviorLevel, DeliveryPreference, Order } from '../../../shared/models/order.model';

@Component({
  selector: 'app-create-order',
  templateUrl: './create-order.component.html',
  styleUrls: ['./create-order.component.scss']
})
export class CreateOrderComponent {
  form: FormGroup;
  loading = false;
  error = '';
  behaviorLevels = Object.values(BehaviorLevel);
  deliveryPreferences = Object.values(DeliveryPreference);

  constructor(
    private fb: FormBuilder,
    private orderService: OrderService,
    private router: Router
  ) {
    this.form = this.fb.group({
      childName: ['', Validators.required],
      childAge: ['', [Validators.required, Validators.min(0)]],
      city: ['', Validators.required],
      state: ['', Validators.required],
      wishList: [[], Validators.required],
      behaviorLevel: ['', Validators.required],
      additionalNotes: [''],
      deliveryPreference: ['', Validators.required]
    });
  }

  addWish(wish: string): void {
    if (wish.trim()) {
      const currentList = this.form.get('wishList')?.value || [];
      currentList.push(wish);
      this.form.get('wishList')?.setValue(currentList);
    }
  }

  removeWish(index: number): void {
    const currentList = this.form.get('wishList')?.value;
    currentList.splice(index, 1);
    this.form.get('wishList')?.setValue(currentList);
  }

  onSubmit(): void {
    if (this.form.invalid) return;

    this.loading = true;
    this.error = '';

    const order: Order = this.form.value;

    this.orderService.createOrder(order).subscribe({
      next: (response) => {
        if (response.success) {
          this.router.navigate(['/orders']);
        }
      },
      error: (error) => {
        this.error = error?.error?.message || 'Erro ao criar pedido';
        this.loading = false;
      },
      complete: () => {
        this.loading = false;
      }
    });
  }
}