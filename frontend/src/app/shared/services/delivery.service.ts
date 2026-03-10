import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Delivery, DeliveryStatus } from '../models/delivery.model';
import { ApiResponse } from '../models/order.model';
import { AuthService } from './auth.service';

@Injectable({
  providedIn: 'root'
})
export class DeliveryService {
  private apiUrl = 'http://localhost:8000/api/v1/deliveries';

  constructor(
    private http: HttpClient,
    private authService: AuthService
  ) {}

  private getHeaders(): HttpHeaders {
    const token = this.authService.getToken();
    return new HttpHeaders({
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  createDelivery(
    orderId: string,
    childName: string,
    address: string,
    city: string,
    state: string
  ): Observable<ApiResponse<Delivery>> {
    return this.http.post<ApiResponse<Delivery>>(this.apiUrl, null, {
      headers: this.getHeaders(),
      params: { orderId, childName, address, city, state }
    });
  }

  getDelivery(id: string): Observable<ApiResponse<Delivery>> {
    return this.http.get<ApiResponse<Delivery>>(`${this.apiUrl}/${id}`, {
      headers: this.getHeaders()
    });
  }

  getDeliveryByOrder(orderId: string): Observable<ApiResponse<Delivery>> {
    return this.http.get<ApiResponse<Delivery>>(`${this.apiUrl}/order/${orderId}`, {
      headers: this.getHeaders()
    });
  }

  assignOperator(id: string, operator: string): Observable<ApiResponse<Delivery>> {
    return this.http.put<ApiResponse<Delivery>>(
      `${this.apiUrl}/${id}/assign`,
      null,
      {
        headers: this.getHeaders(),
        params: { operator }
      }
    );
  }

  updateStatus(id: string, status: DeliveryStatus): Observable<ApiResponse<Delivery>> {
    return this.http.put<ApiResponse<Delivery>>(
      `${this.apiUrl}/${id}/status`,
      null,
      {
        headers: this.getHeaders(),
        params: { status }
      }
    );
  }

  getDeliveriesByLocation(city: string, state: string): Observable<ApiResponse<Delivery[]>> {
    return this.http.get<ApiResponse<Delivery[]>>(
      `${this.apiUrl}/location`,
      {
        headers: this.getHeaders(),
        params: { city, state }
      }
    );
  }
}