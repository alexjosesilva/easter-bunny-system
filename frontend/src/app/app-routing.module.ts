import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './features/auth/login/login.component';
import { CreateOrderComponent } from './features/orders/create/create-order.component';
import { ListOrdersComponent } from './features/orders/list/list-orders.component';
import { AuthGuard } from './shared/guards/auth.guard';

const routes: Routes = [
  { path: '', redirectTo: '/dashboard', pathMatch: 'full' },
  { path: 'auth/login', component: LoginComponent },
  { path: 'orders/create', component: CreateOrderComponent, canActivate: [AuthGuard] },
  { path: 'orders', component: ListOrdersComponent, canActivate: [AuthGuard] },
  { path: '**', redirectTo: '/auth/login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }